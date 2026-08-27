package com.example.roost.presentation.userfeed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.roost.domain.model.NewUser
import com.example.roost.domain.model.RepositoryResult
import com.example.roost.domain.model.User
import com.example.roost.domain.model.UserDataError
import com.example.roost.domain.model.UserId
import com.example.roost.domain.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class UserFeedUiState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
)

sealed interface UserFeedEvent {
    data class UserCreated(val name: String) : UserFeedEvent
    data class DeletePending(val userId: UserId, val name: String) : UserFeedEvent
    data class Error(val message: String) : UserFeedEvent
}

class UserFeedViewModel(
    private val repository: UserRepository,
) : ViewModel() {

    internal constructor(
        repository: UserRepository,
        testScope: CoroutineScope,
    ) : this(repository) {
        injectedScope = testScope
    }

    private var injectedScope: CoroutineScope? = null
    private val coroutineScope: CoroutineScope
        get() = injectedScope ?: viewModelScope

    private val _uiState = MutableStateFlow(UserFeedUiState())
    val uiState: StateFlow<UserFeedUiState> = _uiState.asStateFlow()

    private val eventsMutable = MutableSharedFlow<UserFeedEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<UserFeedEvent> = eventsMutable.asSharedFlow()

    private val pendingDeleteJobs = mutableMapOf<UserId, Job>()
    private var refreshJob: Job? = null

    init {
        coroutineScope.launch {
            repository.observeUsers().collect { users ->
                _uiState.update {
                    it.copy(
                        users = users,
                        isLoading = false,
                    )
                }
            }
        }
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return

        refreshJob = coroutineScope.launch {
            val hasData = _uiState.value.users.isNotEmpty()

            _uiState.update {
                it.copy(
                    isRefreshing = hasData,
                    isLoading = !hasData,
                )
            }

            when (val result = repository.refresh()) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            isLoading = false,
                            isOffline = false,
                        )
                    }
                }

                is RepositoryResult.Failure -> {
                    val isOfflineError = result.error == UserDataError.NoConnection

                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            isLoading = false,
                            isOffline = isOfflineError,
                        )
                    }

                    if (!isOfflineError) {
                        eventsMutable.emit(UserFeedEvent.Error(result.error.toUiMessage()))
                    }
                }
            }
        }
    }

    fun createUser(input: NewUser) {
        coroutineScope.launch {
            when (val result = repository.create(input)) {
                is RepositoryResult.Success -> {
                    eventsMutable.emit(UserFeedEvent.UserCreated(result.value.name))

                    when (val flushResult = repository.flushPendingMutations()) {
                        is RepositoryResult.Success -> Unit
                        is RepositoryResult.Failure -> {
                            if (flushResult.error == UserDataError.NoConnection) {
                                _uiState.update { it.copy(isOffline = true) }
                            } else {
                                eventsMutable.emit(
                                    UserFeedEvent.Error(flushResult.error.toUiMessage())
                                )
                            }
                        }
                    }
                }

                is RepositoryResult.Failure -> {
                    eventsMutable.emit(UserFeedEvent.Error(result.error.toUiMessage()))
                }
            }
        }
    }

    fun deleteUser(user: User) {
        coroutineScope.launch {
            when (val result = repository.requestDelete(user.id)) {
                is RepositoryResult.Success -> {
                    eventsMutable.emit(UserFeedEvent.DeletePending(user.id, user.name))
                    pendingDeleteJobs[user.id] = coroutineScope.launch {
                        delay(5_000.milliseconds)

                        when (val commitResult = repository.commitDelete(user.id)) {
                            is RepositoryResult.Success -> Unit
                            is RepositoryResult.Failure -> {
                                if (commitResult.error == UserDataError.NoConnection) {
                                    _uiState.update { it.copy(isOffline = true) }
                                } else {
                                    eventsMutable.emit(
                                        UserFeedEvent.Error(commitResult.error.toUiMessage())
                                    )
                                }
                            }
                        }

                        pendingDeleteJobs.remove(user.id)
                    }
                }

                is RepositoryResult.Failure -> {
                    eventsMutable.emit(UserFeedEvent.Error(result.error.toUiMessage()))
                }
            }
        }
    }

    fun undoDelete(userId: UserId) {
        pendingDeleteJobs.remove(userId)?.cancel()
        coroutineScope.launch {
            when (val result = repository.undoDelete(userId)) {
                is RepositoryResult.Success -> Unit
                is RepositoryResult.Failure -> {
                    eventsMutable.emit(UserFeedEvent.Error(result.error.toUiMessage()))
                }
            }
        }
    }
}

private fun UserDataError.toUiMessage(): String = when (this) {
    UserDataError.NoConnection -> "No internet connection."
    UserDataError.RequestTimedOut -> "The request timed out."
    UserDataError.Unauthorized -> "You are not authorized."
    UserDataError.Forbidden -> "Access was denied."
    UserDataError.NotFound -> "The requested user was not found."
    UserDataError.RateLimited -> "Too many requests. Please try again shortly."
    is UserDataError.Server -> "Server error (${this.statusCode})."
    UserDataError.Unknown -> "Something went wrong."
}

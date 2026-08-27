package com.example.roost.presentation.userfeed

import com.example.roost.domain.model.NewUser
import com.example.roost.domain.model.RepositoryResult
import com.example.roost.domain.model.User
import com.example.roost.domain.model.UserAccountStatus
import com.example.roost.domain.model.UserDataError
import com.example.roost.domain.model.UserGender
import com.example.roost.domain.model.UserId
import com.example.roost.domain.model.UserSyncStatus
import com.example.roost.domain.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class UserFeedViewModelTest {

    @Test
    fun initial_state_starts_loading_until_user_refreshes() = runTest {
        val repository = FakeUserRepository()

        val viewModel = UserFeedViewModel(repository, viewModelScope())
        runCurrent()

        assertEquals(0, repository.refreshCalls)
        assertTrue(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isRefreshing)
        assertFalse(viewModel.uiState.value.isOffline)
        assertTrue(viewModel.uiState.value.users.isEmpty())
    }

    @Test
    fun manual_refresh_clears_loading_when_repository_succeeds() = runTest {
        val repository = FakeUserRepository()

        val viewModel = UserFeedViewModel(repository, viewModelScope())
        runCurrent()

        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(1, repository.refreshCalls)
        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isRefreshing)
        assertFalse(viewModel.uiState.value.isOffline)
    }

    @Test
    fun failed_refresh_with_cached_users_keeps_users_and_marks_feed_offline() = runTest {
        val cachedUser = sampleUser()
        val repository = FakeUserRepository()

        val viewModel = UserFeedViewModel(repository, viewModelScope())
        runCurrent()

        repository.users.value = listOf(cachedUser)
        runCurrent()

        repository.refreshResult = RepositoryResult.Failure(UserDataError.NoConnection)
        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(listOf(cachedUser), viewModel.uiState.value.users)
        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isRefreshing)
        assertTrue(viewModel.uiState.value.isOffline)
    }

    @Test
    fun creating_a_user_announces_it_then_flushes_pending_mutations() = runTest {
        val repository = FakeUserRepository().apply {
            createResult = RepositoryResult.Success(sampleUser(name = "Grace Hopper"))
        }

        val viewModel = UserFeedViewModel(repository, viewModelScope())
        runCurrent()

        val eventDeferred = async { viewModel.events.first() }
        runCurrent()

        viewModel.createUser(newUser())
        advanceUntilIdle()

        assertEquals(UserFeedEvent.UserCreated("Grace Hopper"), eventDeferred.await())
        assertEquals(1, repository.flushCalls)
    }

    @Test
    fun undo_cancels_a_pending_delete_before_it_is_committed() = runTest {
        val repository = FakeUserRepository()
        val user = sampleUser()

        val viewModel = UserFeedViewModel(repository, viewModelScope())
        runCurrent()

        val eventDeferred = async { viewModel.events.first() }
        runCurrent()

        viewModel.deleteUser(user)
        runCurrent()

        assertEquals(UserFeedEvent.DeletePending(user.id, user.name), eventDeferred.await())

        advanceTimeBy(4_999.milliseconds)
        runCurrent()
        assertTrue(repository.committedIds.isEmpty())

        viewModel.undoDelete(user.id)
        runCurrent()
        advanceTimeBy(1.milliseconds)
        advanceUntilIdle()

        assertEquals(listOf(user.id), repository.undoIds)
        assertTrue(repository.committedIds.isEmpty())
    }

    private fun newUser() = NewUser(
        name = "Grace Hopper",
        email = "grace@example.com",
        gender = UserGender.Female,
        accountStatus = UserAccountStatus.Active,
    )

    private fun sampleUser(name: String = "Ada Lovelace") = User(
        id = UserId.Remote(7),
        name = name,
        email = "ada@example.com",
        gender = UserGender.Female,
        accountStatus = UserAccountStatus.Active,
        firstSeenAt = Instant.fromEpochMilliseconds(1),
        syncStatus = UserSyncStatus.Synced,
    )

    private fun TestScope.viewModelScope(): CoroutineScope =
        CoroutineScope(StandardTestDispatcher(testScheduler))
}

private class FakeUserRepository : UserRepository {
    val users = MutableStateFlow<List<User>>(emptyList())
    var refreshResult: RepositoryResult<Unit> = RepositoryResult.Success(Unit)
    var createResult: RepositoryResult<User> = RepositoryResult.Success(
        User(
            id = UserId.Remote(7),
            name = "Grace Hopper",
            email = "grace@example.com",
            gender = UserGender.Female,
            accountStatus = UserAccountStatus.Active,
            firstSeenAt = Instant.fromEpochMilliseconds(1),
            syncStatus = UserSyncStatus.Synced,
        ),
    )
    var refreshCalls = 0
    var flushCalls = 0
    val committedIds = mutableListOf<UserId>()
    val undoIds = mutableListOf<UserId>()

    override fun observeUsers(): Flow<List<User>> = users

    override suspend fun refresh(): RepositoryResult<Unit> =
        refreshResult.also { refreshCalls++ }

    override suspend fun create(user: NewUser): RepositoryResult<User> =
        createResult

    override suspend fun requestDelete(userId: UserId): RepositoryResult<Unit> =
        RepositoryResult.Success(Unit)

    override suspend fun undoDelete(userId: UserId): RepositoryResult<Unit> =
        RepositoryResult.Success(Unit).also { undoIds += userId }

    override suspend fun commitDelete(userId: UserId): RepositoryResult<Unit> =
        RepositoryResult.Success(Unit).also { committedIds += userId }

    override suspend fun flushPendingMutations(): RepositoryResult<Unit> =
        RepositoryResult.Success(Unit).also { flushCalls++ }
}

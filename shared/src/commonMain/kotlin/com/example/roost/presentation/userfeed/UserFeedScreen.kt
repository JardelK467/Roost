package com.example.roost.presentation.userfeed

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.roost.domain.model.NewUser
import com.example.roost.domain.model.User
import com.example.roost.domain.model.UserAccountStatus
import com.example.roost.domain.model.UserGender
import com.example.roost.domain.model.UserId
import com.example.roost.domain.model.UserSyncStatus
import com.example.roost.presentation.userfeed.components.AddUserDialog
import com.example.roost.presentation.userfeed.components.AdaptiveUserContent
import com.example.roost.presentation.userfeed.components.NoInternetState
import com.example.roost.presentation.userfeed.components.NoUsersEmptyState
import com.example.roost.presentation.userfeed.components.ObserveUserFeedEvents
import com.example.roost.presentation.userfeed.components.ShimmerUserList
import com.example.roost.presentation.userfeed.components.UserFeedSnackbarHost
import com.example.roost.presentation.userfeed.theme.LocalThemeState
import com.example.roost.presentation.userfeed.theme.ThemeState
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun UserFeedScreenRoot(
    viewModel: UserFeedViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    ObserveUserFeedEvents(
        events = viewModel.events,
        snackbarHostState = snackbarHostState,
        onUndoDelete = viewModel::undoDelete,
    )

    UserFeedScreen(
        users = uiState.users,
        isLoading = uiState.isLoading,
        isRefreshing = uiState.isRefreshing,
        isOffline = uiState.isOffline,
        snackbarHostState = snackbarHostState,
        onRefresh = viewModel::refresh,
        onCreateUser = viewModel::createUser,
        onDeleteUser = viewModel::deleteUser,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserFeedScreen(
    users: List<User>,
    isLoading: Boolean,
    isRefreshing: Boolean,
    isOffline: Boolean,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onCreateUser: (NewUser) -> Unit,
    onDeleteUser: (User) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pullRefreshState = rememberPullToRefreshState()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    @Composable
    fun currentThemeState(): ThemeState = LocalThemeState.current

    val themeState = currentThemeState()

    val visibleUsers = users.filterNot { it.syncStatus == UserSyncStatus.PendingDelete }

    Scaffold(
        modifier = modifier,
        snackbarHost = { UserFeedSnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Users") },
                actions = {
                    TextButton(onClick = themeState::toggle) {
                        Text(if (themeState.isDarkTheme) "Light" else "Dark")
                    }

                    Button(onClick = { showAddDialog = true }) {
                        Text("Add")
                    }
                }
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                visibleUsers.isEmpty() && isLoading -> {
                    ShimmerUserList(modifier = Modifier.fillMaxSize())
                }

                visibleUsers.isEmpty() && isOffline -> {
                    NoInternetState(
                        onRetry = onRefresh,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                visibleUsers.isEmpty() -> {
                    NoUsersEmptyState(
                        onRefresh = onRefresh,
                        onCreateUser = { showAddDialog = true },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                else -> {
                    AdaptiveUserContent(
                        users = users,
                        onDelete = onDeleteUser,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddUserDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { newUser ->
                onCreateUser(newUser)
                showAddDialog = false
            },
        )
    }
}

object UserFeedPreviewData {
    val users = listOf(
        User(
            id = UserId.Remote(1),
            name = "Ava Smith",
            email = "ava.smith@example.com",
            gender = UserGender.Female,
            accountStatus = UserAccountStatus.Active,
            firstSeenAt = Instant.fromEpochMilliseconds(1_725_000_000_000),
            syncStatus = UserSyncStatus.Synced,
        ),
        User(
            id = UserId.Remote(2),
            name = "Noah Brown",
            email = "noah.brown@example.com",
            gender = UserGender.Male,
            accountStatus = UserAccountStatus.Inactive,
            firstSeenAt = Instant.fromEpochMilliseconds(1_725_050_000_000),
            syncStatus = UserSyncStatus.PendingDelete,
        ),
        User(
            id = UserId.Temporary("temp-3"),
            name = "Zara Wilson",
            email = "zara.wilson@example.com",
            gender = UserGender.Female,
            accountStatus = UserAccountStatus.Active,
            firstSeenAt = Instant.fromEpochMilliseconds(1_725_100_000_000),
            syncStatus = UserSyncStatus.PendingCreate,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun UserFeedScreenPreview() {
    UserFeedScreen(
        users = UserFeedPreviewData.users,
        isLoading = false,
        isRefreshing = false,
        isOffline = false,
        snackbarHostState = remember { SnackbarHostState() },
        onRefresh = {},
        onCreateUser = {},
        onDeleteUser = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun UserFeedScreenLoadingPreview() {
    UserFeedScreen(
        users = emptyList(),
        isLoading = true,
        isRefreshing = false,
        isOffline = false,
        snackbarHostState = remember { SnackbarHostState() },
        onRefresh = {},
        onCreateUser = {},
        onDeleteUser = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun UserFeedScreenOfflinePreview() {
    UserFeedScreen(
        users = emptyList(),
        isLoading = false,
        isRefreshing = false,
        isOffline = true,
        snackbarHostState = remember { SnackbarHostState() },
        onRefresh = {},
        onCreateUser = {},
        onDeleteUser = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun UserFeedScreenEmptyPreview() {
    UserFeedScreen(
        users = emptyList(),
        isLoading = false,
        isRefreshing = false,
        isOffline = false,
        snackbarHostState = remember { SnackbarHostState() },
        onRefresh = {},
        onCreateUser = {},
        onDeleteUser = {},
    )
}

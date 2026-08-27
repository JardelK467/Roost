package com.example.roost.presentation.userfeed

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.example.roost.domain.model.User
import com.example.roost.domain.model.UserAccountStatus
import com.example.roost.domain.model.UserGender
import com.example.roost.domain.model.UserId
import com.example.roost.domain.model.UserSyncStatus
import com.example.roost.presentation.userfeed.components.AnimatedUserRow
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

/**
 * Android instrumentation coverage. The Compose rule is Espresso-idling aware and uses
 * semantics queries, which are the supported interaction API for a Compose hierarchy.
 */
class UserFeedScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun userFeed_displaysUsers_andOpensTheAddUserDialog() {
        composeRule.setContent {
            MaterialTheme {
                UserFeedScreen(
                    users = listOf(sampleUser()),
                    isLoading = false,
                    isRefreshing = false,
                    isOffline = false,
                    snackbarHostState = remember { SnackbarHostState() },
                    onRefresh = {},
                    onCreateUser = {},
                    onDeleteUser = {},
                )
            }
        }

        composeRule.onNodeWithText("Users").assertIsDisplayed()
        composeRule.onNodeWithText("Ada Lovelace").assertIsDisplayed()
        composeRule.onNodeWithText("ada@example.com").assertIsDisplayed()

        composeRule.onNodeWithText("Add").performClick()

        composeRule.onNodeWithText("Add user").assertIsDisplayed()
        composeRule.onNodeWithText("Create").assertIsDisplayed()
    }

    @Test
    fun userFeed_emptyState_opensTheAddUserDialog() {
        composeRule.setContent {
            MaterialTheme {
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
        }

        composeRule.onNodeWithText("No users yet").assertIsDisplayed()
        composeRule.onNodeWithText("Add user").performClick()
        composeRule.onNodeWithText("Create").assertIsDisplayed()
    }

    @Test
    fun userRow_longPress_showsConfirmationAndDeletesWhenConfirmed() {
        val user = sampleUser()
        var deleted: User? = null
        composeRule.setContent {
            MaterialTheme {
                AnimatedUserRow(user = user, onDelete = { deleted = it })
            }
        }

        composeRule.onNodeWithText(user.name).performTouchInput { longClick() }
        composeRule.onNodeWithText("Delete Ada Lovelace?").assertIsDisplayed()
        composeRule.onNodeWithText("Delete").performClick()

        assertEquals(user, deleted)
    }

    private fun sampleUser() = User(
        id = UserId.Remote(1),
        name = "Ada Lovelace",
        email = "ada@example.com",
        gender = UserGender.Female,
        accountStatus = UserAccountStatus.Active,
        firstSeenAt = Instant.fromEpochMilliseconds(1),
        syncStatus = UserSyncStatus.Synced,
    )
}

package com.example.roost.presentation.userfeed.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.roost.domain.model.NewUser
import com.example.roost.domain.model.User
import com.example.roost.domain.model.UserAccountStatus
import com.example.roost.domain.model.UserGender
import com.example.roost.domain.model.UserId
import com.example.roost.domain.model.UserSyncStatus
import com.example.roost.presentation.userfeed.UserFeedEvent
import com.example.roost.presentation.userfeed.helpers.CONTENT_MAX_WIDTH
import com.example.roost.presentation.userfeed.helpers.TWO_PANE_BREAKPOINT
import com.example.roost.presentation.userfeed.helpers.rememberTimeAgo
import com.example.roost.presentation.userfeed.helpers.validateEmail
import com.example.roost.presentation.userfeed.helpers.validateName
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import roost.shared.generated.resources.Res
import roost.shared.generated.resources.ic_cloud_off_24px
import roost.shared.generated.resources.ic_person_off_24px

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUserDialog(
    onDismiss: () -> Unit,
    onConfirm: (NewUser) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf(UserGender.Male) }

    var nameTouched by rememberSaveable { mutableStateOf(false) }
    var emailTouched by rememberSaveable { mutableStateOf(false) }

    val nameError by remember(name) { derivedStateOf { validateName(name) } }
    val emailError by remember(email) { derivedStateOf { validateEmail(email) } }
    val isFormValid by remember(nameError, emailError) {
        derivedStateOf { nameError == null && emailError == null }
    }

    val scale = remember { mutableStateOf(0.92f) }
    val alpha = remember { mutableStateOf(0f) }

    val animatedScale by animateFloatAsState(
        targetValue = scale.value,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "dialogScale",
    )

    LaunchedEffect(Unit) {
        scale.value = 1f
        alpha.value = 1f
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .heightIn(max = 520.dp)
                    .graphicsLayer {
                        scaleX = animatedScale
                        scaleY = animatedScale
                    },
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "Add user",
                            style = MaterialTheme.typography.headlineSmall,
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Name") },
                            singleLine = true,
                            isError = nameTouched && nameError != null,
                            supportingText = {
                                if (nameTouched && nameError != null) {
                                    Text(nameError!!)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged {
                                    if (!it.isFocused && name.isNotEmpty()) {
                                        nameTouched = true
                                    }
                                },
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            singleLine = true,
                            isError = emailTouched && emailError != null,
                            supportingText = {
                                if (emailTouched && emailError != null) {
                                    Text(emailError!!)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged {
                                    if (!it.isFocused && email.isNotEmpty()) {
                                        emailTouched = true
                                    }
                                },
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Gender",
                                style = MaterialTheme.typography.labelLarge,
                            )

                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                UserGender.entries.forEachIndexed { index, option ->
                                    SegmentedButton(
                                        selected = gender == option,
                                        onClick = { gender = option },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = UserGender.entries.size,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(option.name)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(onClick = onDismiss) {
                            Text("Cancel")
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = {
                                onConfirm(
                                    NewUser(
                                        name = name.trim(),
                                        email = email.trim(),
                                        gender = gender,
                                        accountStatus = UserAccountStatus.Active,
                                    )
                                )
                            },
                            enabled = isFormValid,
                        ) {
                            Text("Create")
                        }
                    }
                }
            }
        }
    }
}




@Composable
fun UserFeedSnackbarHost(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = snackbarHostState, modifier = modifier)
}

@Composable
fun ObserveUserFeedEvents(
    events: Flow<UserFeedEvent>,
    snackbarHostState: SnackbarHostState,
    onUndoDelete: (UserId) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(events, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            events.collect { event ->
                when (event) {
                    is UserFeedEvent.UserCreated -> {
                        snackbarHostState.showSnackbar(
                            message = "${event.name} added",
                            duration = SnackbarDuration.Short,
                        )
                    }

                    is UserFeedEvent.DeletePending -> {
                        val result = snackbarHostState.showSnackbar(
                            message = "${event.name} deleted",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short,
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            onUndoDelete(event.userId)
                        }
                    }

                    is UserFeedEvent.Error -> {
                        snackbarHostState.showSnackbar(
                            message = event.message,
                            duration = SnackbarDuration.Short,
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun FeedStateScreen(
    icon: DrawableResource,
    title: String,
    message: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.height(48.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (secondaryLabel != null && onSecondary != null) {
                    OutlinedButton(onClick = onSecondary) { Text(secondaryLabel) }
                }
                Button(onClick = onPrimary) { Text(primaryLabel) }
            }
        }
    }
}


@Composable
fun NoInternetState(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    FeedStateScreen(
        icon = Res.drawable.ic_cloud_off_24px,
        title = "No internet connection",
        message = "Check your connection and try again.",
        primaryLabel = "Retry",
        onPrimary = onRetry,
        modifier = modifier,
    )
}

@Composable
fun NoUsersEmptyState(
    onRefresh: () -> Unit,
    onCreateUser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FeedStateScreen(
        icon = Res.drawable.ic_person_off_24px,
        title = "No users yet",
        message = "Add your first user or pull to refresh.",
        primaryLabel = "Add user",
        onPrimary = onCreateUser,
        secondaryLabel = "Refresh",
        onSecondary = onRefresh,
        modifier = modifier,
    )
}

@Composable
fun AnimatedUserRow(
    user: User,
    onDelete: (User) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = user.syncStatus != UserSyncStatus.PendingDelete,
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier,
    ) {
        UserRow(user = user, onDelete = { onDelete(user) })
    }
}

@Composable
private fun UserRow(
    user: User,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showConfirmDialog by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(targetValue = if (isPressed) 1.03f else 1f)
    val addedAgo = rememberTimeAgo(user.firstSeenAt)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .combinedClickable(
                interactionSource = interactionSource,
                onClick = {},
                onLongClick = { showConfirmDialog = true },
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = user.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = user.email, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Account: ${user.accountStatus} · Added $addedAgo",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Delete ${user.name}?") },
            text = { Text("This user will be removed. You can undo shortly after.") },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmDialog = false
                    onDelete()
                }) { Text("Delete") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirmDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
fun AdaptiveUserContent(
    users: List<User>,
    onDelete: (User) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val useTwoPane = maxWidth >= TWO_PANE_BREAKPOINT

        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = CONTENT_MAX_WIDTH),
        ) {
            if (useTwoPane) {
                MasterDetailContent(users = users, onDelete = onDelete)
            } else {
                SingleColumnContent(users = users, onDelete = onDelete)
            }
        }
    }
}

@Composable
private fun SingleColumnContent(
    users: List<User>,
    onDelete: (User) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
    ) {
        items(items = users, key = { it.id.stableKey() }) { user ->
            AnimatedUserRow(user = user, onDelete = onDelete, modifier = Modifier.padding(bottom = 12.dp))
        }
    }
}

@Composable
private fun MasterDetailContent(
    users: List<User>,
    onDelete: (User) -> Unit,
) {
    var selectedUserId by remember(users) {
        mutableStateOf(users.firstOrNull()?.id)
    }

    val selectedUser = users.firstOrNull { it.id == selectedUserId } ?: users.firstOrNull()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(0.48f)
                .fillMaxHeight(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = users, key = { it.id.stableKey() }) { user ->
                SelectableUserRow(
                    user = user,
                    selected = user.id == selectedUser?.id,
                    onClick = { selectedUserId = user.id },
                    onDelete = { onDelete(user) },
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
        )

        UserDetailPane(
            user = selectedUser,
            modifier = Modifier
                .weight(0.52f)
                .fillMaxHeight()
                .padding(vertical = 24.dp),
        )
    }
}

@Composable
private fun SelectableUserRow(
    user: User,
    selected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showConfirmDialog by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 1.02f else 1f,
        label = "rowScale",
    )

    val addedAgo = rememberTimeAgo(user.firstSeenAt)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = { showConfirmDialog = true },
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = user.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Account: ${user.accountStatus} · Added $addedAgo",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Delete ${user.name}?") },
            text = { Text("This user will be removed. You can undo shortly after.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false
                        onDelete()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}



@Composable
private fun UserDetailPane(user: User?, modifier: Modifier = Modifier) {
    if (user == null) {
        Text("Select a user to see details", style = MaterialTheme.typography.bodyLarge, modifier = modifier)
        return
    }
    Column(modifier = modifier) {
        Text(user.name, style = MaterialTheme.typography.headlineMedium)
        Text(user.email, style = MaterialTheme.typography.bodyLarge)
        Text("Account: ${user.accountStatus}", style = MaterialTheme.typography.bodyMedium)
    }
}

fun UserId.stableKey(): String = when (this) {
    is UserId.Remote -> "remote:$value"
    is UserId.Temporary -> "temporary:$value"
}

/**
 * Draws an animated light-band gradient behind the modified content, mimicking
 * the classic "shimmer" skeleton-loading effect. Apply on top of a Box/Card
 * with the same dimensions as the real content it's standing in for.
 */
fun Modifier.shimmerEffect(): Modifier = composed {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f),
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_translate",
    )

    background(
        brush = Brush.linearGradient(
            colors = shimmerColors,
            start = Offset(translateAnim - 500f, 0f),
            end = Offset(translateAnim, 0f),
        )
    )
}

@Composable
private fun ShimmerUserRow(modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmerEffect()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmerEffect()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmerEffect()
            )
        }
    }
}

@Composable
fun ShimmerUserList(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(6) { ShimmerUserRow() }
    }
}



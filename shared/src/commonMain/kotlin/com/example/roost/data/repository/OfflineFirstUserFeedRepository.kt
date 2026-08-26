package com.example.roost.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.roost.data.network.GoRestUserApi
import com.example.roost.data.network.GoRestUserDto
import com.example.roost.database.RoostDatabase
import com.example.roost.domain.model.FeedSyncStatus
import com.example.roost.domain.model.RepositoryResult
import com.example.roost.domain.model.User
import com.example.roost.domain.model.UserAccountStatus
import com.example.roost.domain.model.UserGender
import com.example.roost.domain.model.UserId
import com.example.roost.domain.model.UserSyncStatus
import com.example.roost.domain.repository.UserFeedRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Instant

internal class OfflineFirstUserFeedRepository(
    private val database: RoostDatabase,
    private val api: GoRestUserApi,
) : UserFeedRepository {
    private val syncStatus = MutableStateFlow<FeedSyncStatus>(FeedSyncStatus.Idle)

    override fun observeUsers(): Flow<List<User>> = database.userQueries.selectDisplayUsers()
        .asFlow()
        .mapToList(Dispatchers.Default)
        .map { rows -> rows.map { it.toDomain() } }

    override fun observeFeedSyncStatus(): Flow<FeedSyncStatus> = syncStatus

    override suspend fun refresh(): RepositoryResult<Unit> {
        syncStatus.value = FeedSyncStatus.Refreshing
        return when (val result = api.fetchLastPage()) {
            is RepositoryResult.Success -> {
                database.transaction { result.value.forEach(::upsertRemoteUser) }
                syncStatus.value = FeedSyncStatus.Idle
                RepositoryResult.Success(Unit)
            }
            is RepositoryResult.Failure -> {
                syncStatus.value = FeedSyncStatus.Failed(result.error)
                result
            }
        }
    }

    private fun upsertRemoteUser(remote: GoRestUserDto) {
        val existing = database.userQueries.selectByRemoteId(remote.id).executeAsOneOrNull()
        if (existing?.sync_status == PENDING_DELETE) return

        database.userQueries.upsertUser(
            local_id = "remote:${remote.id}", remote_id = remote.id, name = remote.name, email = remote.email,
            gender = remote.gender, account_status = remote.status,
            first_seen_at_epoch_millis = existing?.first_seen_at_epoch_millis ?: Clock.System.now().toEpochMilliseconds(),
            sync_status = VISIBLE, pending_delete_at_epoch_millis = null,
        )
    }

    private fun com.example.roost.database.User.toDomain() = User(
        id = remote_id?.let(UserId::Remote) ?: UserId.Temporary(local_id.removePrefix("temporary:")),
        name = name, email = email,
        gender = if (gender == "female") UserGender.Female else UserGender.Male,
        accountStatus = if (account_status == "inactive") UserAccountStatus.Inactive else UserAccountStatus.Active,
        firstSeenAt = Instant.fromEpochMilliseconds(first_seen_at_epoch_millis),
        syncStatus = when (sync_status) {
            PENDING_CREATE -> UserSyncStatus.PendingCreate
            PENDING_DELETE -> UserSyncStatus.PendingDelete
            DELETED -> UserSyncStatus.Deleted
            else -> UserSyncStatus.Synced
        },
    )

    private companion object {
        const val VISIBLE = "visible"
        const val PENDING_CREATE = "pending_create"
        const val PENDING_DELETE = "pending_delete"
        const val DELETED = "deleted"
    }
}

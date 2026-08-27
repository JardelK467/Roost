package com.example.roost.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.roost.data.mapper.PENDING_CREATE
import com.example.roost.data.mapper.PENDING_DELETE
import com.example.roost.data.mapper.toDomain
import com.example.roost.data.mapper.toDomainAccountStatus
import com.example.roost.data.mapper.toDomainGender
import com.example.roost.data.mapper.toNetwork
import com.example.roost.data.network.GoRestUserDto
import com.example.roost.database.RoostDatabase
import com.example.roost.domain.model.NewUser
import com.example.roost.domain.model.RepositoryResult
import com.example.roost.domain.model.User
import com.example.roost.domain.model.UserDataError
import com.example.roost.domain.model.UserId
import com.example.roost.domain.network.UserRemoteDataSource
import com.example.roost.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

internal class UserRepositoryImpl(
    private val database: RoostDatabase,
    private val service: UserRemoteDataSource,
) : UserRepository {

    override fun observeUsers(): Flow<List<User>> = database.userQueries.selectDisplayUsers()
        .asFlow()
        .mapToList(Dispatchers.Default)
        .map { rows -> rows.map { it.toDomain() } }

    override suspend fun refresh(): RepositoryResult<Unit> {
        return when (val result = service.fetchLastPage()) {
            is RepositoryResult.Success -> {
                database.transaction {
                    result.value.forEach(::upsertRemoteUser)
                }
                RepositoryResult.Success(Unit)
            }

            is RepositoryResult.Failure -> result
        }
    }

    override suspend fun create(user: NewUser): RepositoryResult<User> {
        val now = Clock.System.now().toEpochMilliseconds()
        val localId = "temporary:$now:${user.email}"

        database.userQueries.upsertUser(
            local_id = localId,
            remote_id = null,
            name = user.name,
            email = user.email,
            gender = user.gender.toNetwork(),
            account_status = user.accountStatus.toNetwork(),
            first_seen_at_epoch_millis = now,
            sync_status = PENDING_CREATE,
            pending_delete_at_epoch_millis = null,
        )

        return RepositoryResult.Success(
            database.userQueries.selectByLocalId(localId)
                .executeAsOne()
                .toDomain()
        )
    }

    override suspend fun requestDelete(userId: UserId): RepositoryResult<Unit> {
        val row = findUser(userId) ?: return RepositoryResult.Failure(
            UserDataError.NotFound
        )

        database.userQueries.updateSyncStatus(
            sync_status = PENDING_DELETE,
            pending_delete_at_epoch_millis = Clock.System.now().toEpochMilliseconds(),
            local_id = row.local_id,
        )
        return RepositoryResult.Success(Unit)
    }

    override suspend fun undoDelete(userId: UserId): RepositoryResult<Unit> {
        val row = findUser(userId) ?: return RepositoryResult.Failure(
            UserDataError.NotFound
        )

        if (row.sync_status != PENDING_DELETE) {
            return RepositoryResult.Success(Unit)
        }

        database.userQueries.updateSyncStatus(
            sync_status = if (row.remote_id == null) PENDING_CREATE else com.example.roost.data.mapper.VISIBLE,
            pending_delete_at_epoch_millis = null,
            local_id = row.local_id,
        )

        return RepositoryResult.Success(Unit)
    }

    override suspend fun commitDelete(userId: UserId): RepositoryResult<Unit> {
        val row = findUser(userId) ?: return RepositoryResult.Success(Unit)
        val remoteId = row.remote_id

        if (remoteId == null) {
            database.userQueries.deleteByLocalId(row.local_id)
            return RepositoryResult.Success(Unit)
        }

        return when (val result = service.deleteUser(remoteId)) {
            is RepositoryResult.Success -> {
                database.userQueries.deleteByLocalId(row.local_id)
                RepositoryResult.Success(Unit)
            }
            is RepositoryResult.Failure -> result
        }
    }

    override suspend fun flushPendingMutations(): RepositoryResult<Unit> {
        val pendingDeletes = database.userQueries.selectPendingDeletes().executeAsList()
        for (row in pendingDeletes) {
            val userId = if (row.remote_id != null) {
                UserId.Remote(row.remote_id)
            } else {
                UserId.Temporary(row.local_id.removePrefix("temporary:"))
            }
            val result = commitDelete(userId)
            if (result is RepositoryResult.Failure) return result
        }

        val pendingCreates = database.userQueries.selectPendingCreates().executeAsList()
        for (row in pendingCreates) {
            val result = service.createUser(
                NewUser(
                    name = row.name,
                    email = row.email,
                    gender = row.gender.toDomainGender(),
                    accountStatus = row.account_status.toDomainAccountStatus(),
                )
            )

            when (result) {
                is RepositoryResult.Success -> {
                    val remote = result.value
                    database.userQueries.replaceTemporaryUser(
                        local_id = "remote:${remote.id}",
                        remote_id = remote.id,
                        name = remote.name,
                        email = remote.email,
                        gender = remote.gender,
                        account_status = remote.status,
                        local_id_ = row.local_id,
                    )
                }

                is RepositoryResult.Failure -> return RepositoryResult.Failure(result.error)
            }
        }

        return RepositoryResult.Success(Unit)
    }

    private fun findUser(userId: UserId): com.example.roost.database.User? = when (userId) {
        is UserId.Remote -> database.userQueries.selectByRemoteId(userId.value).executeAsOneOrNull()
        is UserId.Temporary -> database.userQueries.selectByLocalId("temporary:${userId.value}").executeAsOneOrNull()
    }

    private fun upsertRemoteUser(remote: GoRestUserDto) {
        val existing = database.userQueries.selectByRemoteId(remote.id).executeAsOneOrNull()
        if (existing?.sync_status == PENDING_DELETE) return

        database.userQueries.upsertUser(
            local_id = "remote:${remote.id}",
            remote_id = remote.id,
            name = remote.name,
            email = remote.email,
            gender = remote.gender,
            account_status = remote.status,
            first_seen_at_epoch_millis = existing?.first_seen_at_epoch_millis
                ?: Clock.System.now().toEpochMilliseconds(),
            sync_status = com.example.roost.data.mapper.VISIBLE,
            pending_delete_at_epoch_millis = null,
        )
    }
}
package com.example.roost.data.mapper

import com.example.roost.domain.model.User
import com.example.roost.domain.model.UserAccountStatus
import com.example.roost.domain.model.UserGender
import com.example.roost.domain.model.UserId
import com.example.roost.domain.model.UserSyncStatus
import kotlin.time.Instant

internal const val VISIBLE = "visible"
internal const val PENDING_CREATE = "pending_create"
internal const val PENDING_DELETE = "pending_delete"
internal const val DELETED = "deleted"
internal fun com.example.roost.database.User.toDomain(): User = User(
    id = remote_id?.let(UserId::Remote)
        ?: UserId.Temporary(local_id.removePrefix("temporary:")),
    name = name,
    email = email,
    gender = if (gender == "female") UserGender.Female else UserGender.Male,
    accountStatus = if (account_status == "inactive") {
        UserAccountStatus.Inactive
    } else {
        UserAccountStatus.Active
    },
    firstSeenAt = Instant.fromEpochMilliseconds(first_seen_at_epoch_millis),
    syncStatus = when (sync_status) {
        PENDING_CREATE -> UserSyncStatus.PendingCreate
        PENDING_DELETE -> UserSyncStatus.PendingDelete
        DELETED -> UserSyncStatus.Deleted
        else -> UserSyncStatus.Synced
    },
)


internal fun String.toDomainGender() =
    if (this == "female") UserGender.Female else UserGender.Male

internal fun String.toDomainAccountStatus() =
    if (this == "inactive") UserAccountStatus.Inactive else UserAccountStatus.Active

internal fun UserGender.toNetwork() =
    if (this == UserGender.Female) "female" else "male"

internal fun UserAccountStatus.toNetwork() =
    if (this == UserAccountStatus.Inactive) "inactive" else "active"


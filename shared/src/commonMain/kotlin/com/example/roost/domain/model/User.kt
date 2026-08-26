package com.example.roost.domain.model

import kotlinx.datetime.Instant

sealed interface UserId {
    data class Remote(val value: Long) : UserId

    /** Stable only on this device until the create request receives a server ID. */
    data class Temporary(val value: String) : UserId
}

data class User(
    val id: UserId,
    val name: String,
    val email: String,
    val gender: UserGender,
    val accountStatus: UserAccountStatus,
    val firstSeenAt: Instant,
    val syncStatus: UserSyncStatus = UserSyncStatus.Synced,
)

data class NewUser(
    val name: String,
    val email: String,
    val gender: UserGender,
    val accountStatus: UserAccountStatus,
)

enum class UserGender {
    Male,
    Female,
}

enum class UserAccountStatus {
    Active,
    Inactive,
}

/** Durable local lifecycle used by the offline-first repository. */
enum class UserSyncStatus {
    Synced,
    PendingCreate,
    PendingDelete,
    Deleted,
}

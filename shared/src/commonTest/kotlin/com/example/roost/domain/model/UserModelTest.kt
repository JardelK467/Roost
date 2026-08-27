package com.example.roost.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant

class UserModelTest {
    @Test
    fun temporary_users_retain_their_local_lifecycle_until_reconciliation() {
        val user = User(
            id = UserId.Temporary("local-1"),
            name = "Ada Lovelace",
            email = "ada@example.com",
            gender = UserGender.Female,
            accountStatus = UserAccountStatus.Active,
            firstSeenAt = Instant.parse("2026-08-26T12:00:00Z"),
            syncStatus = UserSyncStatus.PendingCreate,
        )

        assertIs<UserId.Temporary>(user.id)
        assertEquals(UserSyncStatus.PendingCreate, user.syncStatus)
    }
}

package com.example.roost.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.datetime.Instant

class UserModelTest {
    @Test
    fun `temporary users retain their local lifecycle until reconciliation`() {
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

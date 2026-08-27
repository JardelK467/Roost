package com.example.roost.data.repository

import com.example.roost.data.network.GoRestUserDto
import com.example.roost.domain.model.NewUser
import com.example.roost.domain.model.RepositoryResult
import com.example.roost.domain.model.UserAccountStatus
import com.example.roost.domain.model.UserDataError
import com.example.roost.domain.model.UserGender
import com.example.roost.domain.model.UserId
import com.example.roost.domain.network.UserRemoteDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class UserRepositoryImplTest {
    @Test
    fun refresh_saves_remote_users_and_exposes_them_from_local_storage() = runBlocking {
        val remote = FakeUserRemoteDataSource().apply {
            fetchResult = RepositoryResult.Success(listOf(remoteUser(id = 42)))
        }
        val harness = UserRepositoryTestHarness(remote)
        try {
            assertIs<RepositoryResult.Success<Unit>>(harness.repository.refresh())
            val users = harness.repository.observeUsers().first()

            assertEquals(1, users.size)
            assertEquals(UserId.Remote(42), users.single().id)
            assertEquals("Ada Lovelace", users.single().name)
        } finally {
            harness.close()
        }
    }

    @Test
    fun create_persists_locally_then_flush_reconciles_it_with_the_remote_use() = runBlocking {
        val input = newUser()
        val remote = FakeUserRemoteDataSource().apply {
            createResult = RepositoryResult.Success(remoteUser(id = 99, name = input.name))
        }
        val harness = UserRepositoryTestHarness(remote)
        try {
            val locallyCreated = assertIs<RepositoryResult.Success<*>>(harness.repository.create(input))
            assertIs<UserId.Temporary>((locallyCreated.value as com.example.roost.domain.model.User).id)

            assertIs<RepositoryResult.Success<Unit>>(harness.repository.flushPendingMutations())
            val reconciledUser = harness.repository.observeUsers().first().single()

            assertEquals(UserId.Remote(99), reconciledUser.id)
            assertEquals("Grace Hopper", reconciledUser.name)
        } finally {
            harness.close()
        }
    }

    @Test
    fun failed_remote_delete_remains_pending_until_it_can_be_undone() = runBlocking {
        val remote = FakeUserRemoteDataSource().apply {
            fetchResult = RepositoryResult.Success(listOf(remoteUser(id = 8)))
            deleteResult = RepositoryResult.Failure(UserDataError.NoConnection)
        }
        val harness = UserRepositoryTestHarness(remote)
        try {
            harness.repository.refresh()
            assertIs<RepositoryResult.Success<Unit>>(harness.repository.requestDelete(UserId.Remote(8)))
            assertTrue(harness.repository.observeUsers().first().isEmpty())

            assertIs<RepositoryResult.Failure>(harness.repository.commitDelete(UserId.Remote(8)))
            assertEquals(listOf(8L), remote.deletedIds)

            assertIs<RepositoryResult.Success<Unit>>(harness.repository.undoDelete(UserId.Remote(8)))
            assertEquals(UserId.Remote(8), harness.repository.observeUsers().first().single().id)
        } finally {
            harness.close()
        }
    }

    private fun newUser() = NewUser(
        name = "Grace Hopper", email = "grace@example.com", gender = UserGender.Female,
        accountStatus = UserAccountStatus.Active,
    )

    private fun remoteUser(id: Long, name: String = "Ada Lovelace") = GoRestUserDto(
        id = id, name = name, email = "user$id@example.com", gender = "female", status = "active",
    )
}

private class FakeUserRemoteDataSource : UserRemoteDataSource {
    var fetchResult: RepositoryResult<List<GoRestUserDto>> = RepositoryResult.Success(emptyList())
    var createResult: RepositoryResult<GoRestUserDto> = RepositoryResult.Failure(UserDataError.Unknown)
    var deleteResult: RepositoryResult<Unit> = RepositoryResult.Success(Unit)
    val deletedIds = mutableListOf<Long>()

    override suspend fun fetchLastPage(): RepositoryResult<List<GoRestUserDto>> = fetchResult
    override suspend fun createUser(input: NewUser): RepositoryResult<GoRestUserDto> = createResult
    override suspend fun deleteUser(remoteId: Long): RepositoryResult<Unit> =
        deleteResult.also { deletedIds += remoteId }
}

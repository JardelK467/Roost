package com.example.roost.domain.repository

import com.example.roost.domain.model.FeedSyncStatus
import com.example.roost.domain.model.NewUser
import com.example.roost.domain.model.RepositoryResult
import com.example.roost.domain.model.User
import com.example.roost.domain.model.UserId
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first boundary for every user action. Implementations persist remote responses
 * before emitting, so presentation code only observes local flows.
 */
interface UserFeedRepository {
    fun observeUsers(): Flow<List<User>>

    fun observeFeedSyncStatus(): Flow<FeedSyncStatus>

    suspend fun refresh(): RepositoryResult<Unit>
}

interface UserRepository : UserFeedRepository {
    suspend fun create(user: NewUser): RepositoryResult<User>

    suspend fun requestDelete(userId: UserId): RepositoryResult<Unit>

    suspend fun undoDelete(userId: UserId): RepositoryResult<Unit>

    suspend fun flushPendingMutations(): RepositoryResult<Unit>
}

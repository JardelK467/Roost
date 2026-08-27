package com.example.roost.data.repository

import com.example.roost.domain.network.UserRemoteDataSource
import com.example.roost.domain.repository.UserRepository

/** Platform-specific database setup; repository assertions remain shared. */
internal expect class UserRepositoryTestHarness(remote: UserRemoteDataSource) {
    val repository: UserRepository

    fun close()
}

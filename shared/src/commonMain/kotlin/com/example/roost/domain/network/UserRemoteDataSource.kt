package com.example.roost.domain.network

import com.example.roost.data.network.GoRestUserDto
import com.example.roost.domain.model.NewUser
import com.example.roost.domain.model.RepositoryResult

internal interface UserRemoteDataSource {
    suspend fun fetchLastPage(): RepositoryResult<List<GoRestUserDto>>
    suspend fun createUser(input: NewUser): RepositoryResult<GoRestUserDto>
    suspend fun deleteUser(remoteId: Long): RepositoryResult<Unit>

}
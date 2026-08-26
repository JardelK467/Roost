package com.example.roost.domain.model

sealed interface RepositoryResult<out T> {
    data class Success<T>(val value: T) : RepositoryResult<T>

    data class Failure(val error: UserDataError) : RepositoryResult<Nothing>
}

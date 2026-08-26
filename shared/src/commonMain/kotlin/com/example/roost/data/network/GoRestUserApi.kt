package com.example.roost.data.network

import com.example.roost.domain.model.RepositoryResult
import com.example.roost.domain.model.UserDataError
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable

internal class GoRestUserApi(private val client: HttpClient) {
    suspend fun fetchLastPage(): RepositoryResult<List<GoRestUserDto>> = try {
        val firstResponse = getPage(1)
        val firstPage = firstResponse.bodyOrNull() ?: return RepositoryResult.Failure(firstResponse.error())
        val lastPage = firstResponse.headers[PAGINATION_PAGES_HEADER]?.toIntOrNull()?.coerceAtLeast(1) ?: 1

        if (lastPage == 1) RepositoryResult.Success(firstPage)
        else {
            val lastResponse = getPage(lastPage)
            val lastUsers = lastResponse.bodyOrNull() ?: return RepositoryResult.Failure(lastResponse.error())
            RepositoryResult.Success(lastUsers)
        }
    } catch (exception: Throwable) {
        RepositoryResult.Failure(exception.toUserDataError())
    }

    private suspend fun getPage(page: Int): HttpResponse = client.get("users") {
        parameter("page", page)
        parameter("per_page", PAGE_SIZE)
    }

    private suspend fun HttpResponse.bodyOrNull(): List<GoRestUserDto>? = if (status.isSuccess()) body() else null

    private fun HttpResponse.error(): UserDataError = when (status.value) {
        401 -> UserDataError.Unauthorized
        403 -> UserDataError.Forbidden
        404 -> UserDataError.NotFound
        429 -> UserDataError.RateLimited
        in 500..599 -> UserDataError.Server(status.value)
        else -> UserDataError.Unknown
    }

    private fun Throwable.toUserDataError(): UserDataError = when (this) {
        is io.ktor.client.plugins.HttpRequestTimeoutException -> UserDataError.RequestTimedOut
        is io.ktor.utils.io.errors.IOException -> UserDataError.NoConnection
        else -> UserDataError.Unknown
    }

    private companion object {
        const val PAGE_SIZE = 20
        const val PAGINATION_PAGES_HEADER = "X-Pagination-Pages"
    }
}

@Serializable
internal data class GoRestUserDto(
    val id: Long,
    val name: String,
    val email: String,
    val gender: String,
    val status: String,
)

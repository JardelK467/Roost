package com.example.roost.domain.model

/**
 * User-safe failures returned from repository actions. The data layer maps Ktor and
 * SQLDelight exceptions into these values before they reach a ViewModel.
 */
sealed interface UserDataError {
    data object NoConnection : UserDataError

    data object RequestTimedOut : UserDataError

    data object Unauthorized : UserDataError

    data object Forbidden : UserDataError

    data object NotFound : UserDataError

    data object RateLimited : UserDataError

    data class Server(val statusCode: Int) : UserDataError

    data object Persistence : UserDataError

    data object Unknown : UserDataError
}

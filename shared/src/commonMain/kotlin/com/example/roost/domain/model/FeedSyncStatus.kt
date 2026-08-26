package com.example.roost.domain.model

sealed interface FeedSyncStatus {
    data object Idle : FeedSyncStatus

    data object Refreshing : FeedSyncStatus

    data class Failed(val error: UserDataError) : FeedSyncStatus
}

sealed interface MutationState {
    data object Idle : MutationState

    data object InFlight : MutationState

    data class Failed(val error: UserDataError) : MutationState
}

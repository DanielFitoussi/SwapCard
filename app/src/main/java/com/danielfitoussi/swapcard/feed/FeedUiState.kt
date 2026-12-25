package com.danielfitoussi.swapcard.feed

import com.danielfitoussi.swapcard.domain.Listing

sealed interface FeedUiState {
    data object Loading : FeedUiState
    data object Empty : FeedUiState
    data object Error : FeedUiState
    data class Content(val listings: List<Listing>) : FeedUiState
}

// Only what the ViewModel acts on. Navigation is a separate lambda of the screen.
sealed interface FeedEvent {
    data object Retry : FeedEvent
}

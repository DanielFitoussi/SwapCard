package com.danielfitoussi.swapcard.mylistings

import com.danielfitoussi.swapcard.domain.Listing

sealed interface MyListingsUiState {
    data object Loading : MyListingsUiState
    data object Empty : MyListingsUiState
    data object Error : MyListingsUiState
    data class Content(val listings: List<Listing>, val justPublished: Boolean = false) : MyListingsUiState
}

// The moves the screen starts, grouped to keep its parameter list within detekt's limit.
class MyListingsNavigation(
    val onCreateListing: () -> Unit,
    val onOpenListing: (String) -> Unit,
    val onEditListing: (String) -> Unit
)

// Only what the ViewModel acts on. Navigation is not an event.
sealed interface MyListingsEvent {
    data object Retry : MyListingsEvent
    data object PublishedShown : MyListingsEvent
}

package com.danielfitoussi.swapcard.listingdetails

import com.danielfitoussi.swapcard.domain.FullListing
import com.danielfitoussi.swapcard.domain.ListingAction

sealed interface ListingDetailsUiState {
    data object Loading : ListingDetailsUiState
    data object Error : ListingDetailsUiState
    data object Unavailable : ListingDetailsUiState

    // The user deleted the listing here; the screen now leaves (A3).
    data object Deleted : ListingDetailsUiState

    // dialog is the action waiting to be confirmed, failed the one that could not be done.
    data class Content(
        val listing: FullListing,
        val allowedActions: Set<ListingAction>,
        val dialog: ListingAction? = null,
        val failed: ListingAction? = null,
        val isWorking: Boolean = false
    ) : ListingDetailsUiState
}

// The moves the screen starts, grouped to keep its parameter list within detekt's limit.
class ListingDetailsNavigation(
    val onBack: () -> Unit,
    val onEdit: () -> Unit,
    val onDeleted: () -> Unit
)

// Only what the ViewModel acts on. Navigation is not an event.
sealed interface ListingDetailsEvent {
    data object Retry : ListingDetailsEvent
    data object AskDelete : ListingDetailsEvent
    data object AskMarkAsSold : ListingDetailsEvent
    data object ConfirmDialog : ListingDetailsEvent
    data object DismissDialog : ListingDetailsEvent
    data object FailureShown : ListingDetailsEvent
}

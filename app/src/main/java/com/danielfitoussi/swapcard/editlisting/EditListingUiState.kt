package com.danielfitoussi.swapcard.editlisting

import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingFields

// Why the last Save did not happen. Nothing sets SaveFailed until a server can refuse a save.
enum class EditError { Incomplete, InvalidPrice, Offline, SaveFailed }

sealed interface EditListingUiState {
    data object Loading : EditListingUiState
    data object LoadError : EditListingUiState

    // Sold or deleted on another device.
    data object Sold : EditListingUiState
    data object Gone : EditListingUiState

    // The change is stored; the screen now leaves (A3).
    data object Saved : EditListingUiState

    // listing is the one the form was filled from; its card and version cannot change.
    data class Form(
        val listing: Listing,
        val fields: ListingFields,
        val error: EditError? = null,
        // Goes up with each failed save, so the same error twice is still a new one.
        val errorId: Int = 0,
        val isSaving: Boolean = false
    ) : EditListingUiState
}

// The moves the screen starts.
class EditListingNavigation(
    val onClose: () -> Unit,
    val onSaved: () -> Unit,
    val onBackToMyListings: () -> Unit
)

// Only what the ViewModel acts on. Navigation is not an event.
sealed interface EditListingEvent {
    data object Retry : EditListingEvent
    data class ConditionChanged(val condition: CardCondition) : EditListingEvent
    data class PriceChanged(val price: String) : EditListingEvent
    data class DescriptionChanged(val description: String) : EditListingEvent
    data class ContactChanged(val contactDetails: String) : EditListingEvent
    data class OpenToTradeChanged(val openToTrade: Boolean) : EditListingEvent
    data object Save : EditListingEvent
}

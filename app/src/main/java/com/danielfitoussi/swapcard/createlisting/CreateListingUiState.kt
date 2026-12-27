package com.danielfitoussi.swapcard.createlisting

import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.ListingField
import com.danielfitoussi.swapcard.domain.ListingFields

// The place of the chosen card in the form.
sealed interface CardSlot {
    data object None : CardSlot
    data object Restoring : CardSlot
    data object NotRestored : CardSlot
    data class Chosen(val card: ChosenCard) : CardSlot
}

enum class CreateListingError { Incomplete, NoCardOrVersion, InvalidPrice, Offline, Unreachable }

sealed interface CreateListingUiState {
    // errorField is the field the message belongs to, or null when it belongs to none.
    // errorId grows with every failure, so the same message twice is two messages.
    data class Form(
        val card: CardSlot,
        val fields: ListingFields,
        val error: CreateListingError? = null,
        val errorField: ListingField? = null,
        val errorId: Int = 0,
        val handledErrorId: Int = 0,
        val isPublishing: Boolean = false
    ) : CreateListingUiState

    data object Published : CreateListingUiState
}

// The moves the screen starts, grouped to keep its parameter list within detekt's limit.
class CreateListingNavigation(
    val onClose: () -> Unit,
    val onChooseCard: () -> Unit,
    val onPublished: () -> Unit
)

// Only what the ViewModel acts on. Navigation is not an event.
sealed interface CreateListingEvent {
    data class ConditionChanged(val condition: CardCondition) : CreateListingEvent
    data class PriceChanged(val price: String) : CreateListingEvent
    data class DescriptionChanged(val description: String) : CreateListingEvent
    data class ContactChanged(val contactDetails: String) : CreateListingEvent
    data class OpenToTradeChanged(val openToTrade: Boolean) : CreateListingEvent
    data object Publish : CreateListingEvent
    data object RetryCard : CreateListingEvent

    // The screen brought the message into view and moved the focus.
    data class ErrorHandled(val errorId: Int) : CreateListingEvent
}

package com.danielfitoussi.swapcard.editlisting

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.EditListingResult
import com.danielfitoussi.swapcard.domain.EditListingUseCase
import com.danielfitoussi.swapcard.domain.FullListing
import com.danielfitoussi.swapcard.domain.ListingAction
import com.danielfitoussi.swapcard.domain.ListingFields
import com.danielfitoussi.swapcard.domain.ViewListingResult
import com.danielfitoussi.swapcard.domain.ViewListingUseCase
import com.danielfitoussi.swapcard.domain.formatPriceInput
import com.danielfitoussi.swapcard.loading.RetryableLoad
import com.danielfitoussi.swapcard.loading.STOP_TIMEOUT_MILLIS
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

private const val KEY_CONDITION = "condition"
private const val KEY_PRICE = "price"
private const val KEY_DESCRIPTION = "description"
private const val KEY_CONTACT = "contact"
private const val KEY_OPEN_TO_TRADE = "openToTrade"

// What the user has changed. A null field shows the listing's own value.
private data class Typed(
    val condition: CardCondition? = null,
    val price: String? = null,
    val description: String? = null,
    val contactDetails: String? = null,
    val openToTrade: Boolean? = null
) {
    fun over(fields: ListingFields) = ListingFields(
        condition = condition ?: fields.condition,
        price = price ?: fields.price,
        description = description ?: fields.description,
        contactDetails = contactDetails ?: fields.contactDetails,
        openToTrade = openToTrade ?: fields.openToTrade
    )

    // Only what was changed is saved, so it survives the app being killed (SL7).
    fun writeTo(state: SavedStateHandle) {
        condition?.let { state[KEY_CONDITION] = it.name }
        price?.let { state[KEY_PRICE] = it }
        description?.let { state[KEY_DESCRIPTION] = it }
        contactDetails?.let { state[KEY_CONTACT] = it }
        openToTrade?.let { state[KEY_OPEN_TO_TRADE] = it }
    }
}

private fun SavedStateHandle.typed() = Typed(
    condition = get<String>(KEY_CONDITION)?.let(CardCondition::valueOf),
    price = get(KEY_PRICE),
    description = get(KEY_DESCRIPTION),
    contactDetails = get(KEY_CONTACT),
    openToTrade = get(KEY_OPEN_TO_TRADE)
)

private fun formOf(full: FullListing) = EditListingUiState.Form(
    listing = full.listing,
    fields = ListingFields(
        condition = full.listing.condition,
        price = formatPriceInput(full.listing.priceCents),
        description = full.description,
        contactDetails = full.contactDetails,
        openToTrade = full.listing.openToTrade
    )
)

@Inject
class EditListingViewModel(
    @Assisted private val listingId: String,
    @Assisted private val savedState: SavedStateHandle,
    viewListing: ViewListingUseCase,
    private val editListing: EditListingUseCase
) : ViewModel() {
    @AssistedFactory
    fun interface Factory {
        fun create(listingId: String, savedState: SavedStateHandle): EditListingViewModel
    }

    // What the user has done. ended replaces the form once there is nothing left to edit.
    private data class Edit(
        val typed: Typed,
        val isSaving: Boolean = false,
        val error: EditError? = null,
        val errorId: Int = 0,
        val ended: EditListingUiState? = null
    ) {
        fun failed(reason: EditError) = copy(error = reason, errorId = errorId + 1)
    }

    private val edit = MutableStateFlow(Edit(savedState.typed()))
    private val load = RetryableLoad(EditListingUiState.Loading, EditListingUiState.LoadError) {
        viewListing(listingId).map(::toUiState)
    }

    // The form as it was first filled.
    private var filled: EditListingUiState.Form? = null

    val uiState: StateFlow<EditListingUiState> = combine(load.states.map(::keepForm), edit, ::withEdit)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), EditListingUiState.Loading)

    fun onEvent(event: EditListingEvent) {
        when (event) {
            EditListingEvent.Retry -> load.retry()
            is EditListingEvent.ConditionChanged -> type { copy(condition = event.condition) }
            is EditListingEvent.PriceChanged -> type { copy(price = event.price) }
            is EditListingEvent.DescriptionChanged -> type { copy(description = event.description) }
            is EditListingEvent.ContactChanged -> type { copy(contactDetails = event.contactDetails) }
            is EditListingEvent.OpenToTradeChanged -> type { copy(openToTrade = event.openToTrade) }
            EditListingEvent.Save -> save()
        }
    }

    private fun toUiState(result: ViewListingResult): EditListingUiState = when {
        result !is ViewListingResult.Shown -> EditListingUiState.Gone
        ListingAction.Edit in result.allowedActions -> formOf(result.listing)
        result.listing.listing.sold -> EditListingUiState.Sold
        // Another user's listing.
        else -> EditListingUiState.Gone
    }

    // A later answer may only say Sold or Gone; it never fills the form again.
    private fun keepForm(loaded: EditListingUiState): EditListingUiState = when (loaded) {
        is EditListingUiState.Form -> filled ?: loaded.also { filled = it }
        EditListingUiState.Loading, EditListingUiState.LoadError -> filled ?: loaded
        else -> loaded
    }

    private fun withEdit(loaded: EditListingUiState, edit: Edit): EditListingUiState = when {
        edit.ended != null -> edit.ended
        loaded is EditListingUiState.Form -> loaded.copy(
            fields = edit.typed.over(loaded.fields),
            error = edit.error,
            errorId = edit.errorId,
            isSaving = edit.isSaving
        )
        else -> loaded
    }

    private fun type(change: Typed.() -> Typed) {
        edit.update { it.copy(typed = it.typed.change()) }
        edit.value.typed.writeTo(savedState)
    }

    private fun save() {
        val form = uiState.value as? EditListingUiState.Form ?: return
        if (edit.value.isSaving) return
        edit.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val result = try {
                editListing(listingId, form.fields)
            } catch (expected: IOException) {
                // No network; the state carries it to the screen (C6.2, S2.3).
                null
            }
            edit.update { it.after(result) }
        }
    }

    // A null result is a save that could not reach the store.
    private fun Edit.after(result: EditListingResult?): Edit {
        val done = copy(isSaving = false)
        return when (result) {
            null -> done.failed(EditError.Offline)
            EditListingResult.Saved -> done.copy(ended = EditListingUiState.Saved)
            EditListingResult.Sold -> done.copy(ended = EditListingUiState.Sold)
            EditListingResult.NotFound, EditListingResult.NotOwner -> done.copy(ended = EditListingUiState.Gone)
            EditListingResult.Incomplete -> done.failed(EditError.Incomplete)
            EditListingResult.InvalidPrice -> done.failed(EditError.InvalidPrice)
        }
    }
}

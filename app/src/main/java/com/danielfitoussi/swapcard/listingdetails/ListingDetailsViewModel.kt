package com.danielfitoussi.swapcard.listingdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.DeleteListingResult
import com.danielfitoussi.swapcard.domain.DeleteListingUseCase
import com.danielfitoussi.swapcard.domain.ListingAction
import com.danielfitoussi.swapcard.domain.MarkAsSoldResult
import com.danielfitoussi.swapcard.domain.MarkAsSoldUseCase
import com.danielfitoussi.swapcard.domain.ViewListingResult
import com.danielfitoussi.swapcard.domain.ViewListingUseCase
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
import kotlinx.coroutines.launch
import java.io.IOException

// Lecture 7 uses @AssistedInject, which needs Metro 0.6.7 (docs/plans/M7-listing-details.md).
@Inject
class ListingDetailsViewModel(
    @Assisted private val listingId: String,
    viewListing: ViewListingUseCase,
    private val deleteListing: DeleteListingUseCase,
    private val markAsSold: MarkAsSoldUseCase
) : ViewModel() {
    @AssistedFactory
    fun interface Factory {
        fun create(listingId: String): ListingDetailsViewModel
    }

    // What the user has asked for. working is what stays on screen while an action runs,
    // so that a listing which is being deleted does not turn into Unavailable.
    private data class Request(
        val dialog: ListingAction? = null,
        val failed: ListingAction? = null,
        val working: ListingDetailsUiState.Content? = null,
        val isDeleted: Boolean = false
    )

    private val request = MutableStateFlow(Request())
    private val load = RetryableLoad(ListingDetailsUiState.Loading, ListingDetailsUiState.Error) {
        viewListing(listingId).map(::toUiState)
    }

    val uiState: StateFlow<ListingDetailsUiState> = combine(load.states, request, ::withRequest)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ListingDetailsUiState.Loading)

    fun onEvent(event: ListingDetailsEvent) {
        when (event) {
            ListingDetailsEvent.Retry -> load.retry()
            ListingDetailsEvent.AskDelete -> ask(ListingAction.Delete)
            ListingDetailsEvent.AskMarkAsSold -> ask(ListingAction.MarkAsSold)
            ListingDetailsEvent.ConfirmDialog -> confirm()
            // While an action runs the dialog stays, and after it there is nothing to close.
            ListingDetailsEvent.DismissDialog -> if (request.value.working == null) request.value = Request()
            ListingDetailsEvent.FailureShown -> request.value = request.value.copy(failed = null)
        }
    }

    private fun toUiState(result: ViewListingResult): ListingDetailsUiState = when (result) {
        ViewListingResult.Unavailable -> ListingDetailsUiState.Unavailable
        is ViewListingResult.Shown -> ListingDetailsUiState.Content(result.listing, result.allowedActions)
    }

    private fun withRequest(loaded: ListingDetailsUiState, request: Request): ListingDetailsUiState = when {
        request.isDeleted -> ListingDetailsUiState.Deleted
        request.working != null -> request.working
        loaded is ListingDetailsUiState.Content -> loaded.copy(dialog = request.dialog, failed = request.failed)
        else -> loaded
    }

    private fun ask(action: ListingAction) {
        val content = uiState.value as? ListingDetailsUiState.Content ?: return
        if (action in content.allowedActions) request.value = Request(dialog = action)
    }

    private fun confirm() {
        val content = uiState.value as? ListingDetailsUiState.Content
        val action = request.value.dialog
        // While an action runs, a second tap does nothing.
        if (content == null || action == null || request.value.working != null) return
        request.value = Request(dialog = action, working = content.copy(failed = null, isWorking = true))
        viewModelScope.launch {
            val isDone = try {
                run(action)
            } catch (expected: IOException) {
                // The state carries the failure to the screen (C7.2, S1.3).
                false
            }
            request.value = when {
                !isDone -> Request(failed = action)
                action == ListingAction.Delete -> Request(isDeleted = true)
                else -> Request()
            }
        }
    }

    // True when the use case did it, false when it refused.
    private suspend fun run(action: ListingAction): Boolean = when (action) {
        ListingAction.Delete -> deleteListing(listingId) == DeleteListingResult.Deleted
        ListingAction.MarkAsSold -> markAsSold(listingId) == MarkAsSoldResult.Sold
        // Editing is a screen of its own, not an action of this one.
        ListingAction.Edit -> false
    }
}

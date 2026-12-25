package com.danielfitoussi.swapcard.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingRepository
import com.danielfitoussi.swapcard.loading.RetryableLoad
import com.danielfitoussi.swapcard.loading.STOP_TIMEOUT_MILLIS
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Inject
class FeedViewModel(repository: ListingRepository) : ViewModel() {
    private val load = RetryableLoad(FeedUiState.Loading, FeedUiState.Error) {
        repository.listings().map(::toUiState)
    }

    val uiState: StateFlow<FeedUiState> = load.states
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), FeedUiState.Loading)

    fun onEvent(event: FeedEvent) {
        when (event) {
            FeedEvent.Retry -> load.retry()
        }
    }

    private fun toUiState(listings: List<Listing>): FeedUiState =
        if (listings.isEmpty()) FeedUiState.Empty else FeedUiState.Content(listings)
}

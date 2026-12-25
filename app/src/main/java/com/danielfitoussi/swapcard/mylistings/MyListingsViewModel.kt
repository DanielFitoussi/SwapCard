package com.danielfitoussi.swapcard.mylistings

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
class MyListingsViewModel(repository: ListingRepository) : ViewModel() {
    private val load = RetryableLoad(MyListingsUiState.Loading, MyListingsUiState.Error) {
        repository.myListings().map(::toUiState)
    }

    val uiState: StateFlow<MyListingsUiState> = load.states
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), MyListingsUiState.Loading)

    fun onEvent(event: MyListingsEvent) {
        when (event) {
            MyListingsEvent.Retry -> load.retry()
        }
    }

    private fun toUiState(listings: List<Listing>): MyListingsUiState =
        if (listings.isEmpty()) MyListingsUiState.Empty else MyListingsUiState.Content(listings)
}

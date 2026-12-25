package com.danielfitoussi.swapcard.mylistings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingRepository
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.io.IOException

private const val STOP_TIMEOUT_MILLIS = 5000L

@Inject
class MyListingsViewModel(private val repository: ListingRepository) : ViewModel() {
    private val retries = MutableStateFlow(0)

    // Set by Retry and used up by the load it starts, so a later restart keeps what is shown.
    private var showLoading = false

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<MyListingsUiState> = retries
        .flatMapLatest { load() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), MyListingsUiState.Loading)

    fun onEvent(event: MyListingsEvent) {
        when (event) {
            MyListingsEvent.Retry -> {
                showLoading = true
                retries.update { it + 1 }
            }
        }
    }

    private fun load(): Flow<MyListingsUiState> = repository.myListings()
        .map(::toUiState)
        .onStart {
            if (showLoading) {
                showLoading = false
                emit(MyListingsUiState.Loading)
            }
        }
        .catch { cause ->
            if (cause !is IOException) throw cause
            emit(MyListingsUiState.Error)
        }

    private fun toUiState(listings: List<Listing>): MyListingsUiState =
        if (listings.isEmpty()) MyListingsUiState.Empty else MyListingsUiState.Content(listings)
}

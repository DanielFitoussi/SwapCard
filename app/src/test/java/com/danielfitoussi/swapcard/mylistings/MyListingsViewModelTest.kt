package com.danielfitoussi.swapcard.mylistings

import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.testing.FakeListingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Instant

private const val LONGER_THAN_THE_STOP_TIMEOUT_MILLIS = 6000L

@OptIn(ExperimentalCoroutinesApi::class)
class MyListingsViewModelTest {

    private val repository = FakeListingRepository()

    private val listing = Listing(
        id = "1",
        cardName = "Charizard",
        setName = "Base Set",
        cardImageUrl = "https://example.com/4",
        version = CardVersion.Holo,
        condition = CardCondition.NearMint,
        priceCents = 12_000,
        openToTrade = true,
        createdAt = Instant.EPOCH
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // uiState only runs while something collects it.
    private fun TestScope.collectedViewModel(): MyListingsViewModel {
        val viewModel = MyListingsViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun c9_1_beforeTheFirstListings_isLoading() = runTest {
        val viewModel = collectedViewModel()

        assertEquals(MyListingsUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun c5_1_onlyMyListings_areShown() = runTest {
        val sold = listing.copy(id = "2", sold = true)
        val viewModel = collectedViewModel()

        repository.emit(listOf(listing.copy(id = "of-another-user")))
        repository.emitMine(listOf(listing, sold))

        assertEquals(MyListingsUiState.Content(listOf(listing, sold)), viewModel.uiState.value)
    }

    @Test
    fun c6_1_editedListing_showsNewValues() = runTest {
        val edited = listing.copy(priceCents = 900, openToTrade = false)
        val viewModel = collectedViewModel()
        repository.emitMine(listOf(listing))

        repository.emitMine(listOf(edited))

        assertEquals(MyListingsUiState.Content(listOf(edited)), viewModel.uiState.value)
    }

    @Test
    fun m4_1_justPublished_isShown() = runTest {
        val viewModel = collectedViewModel()
        repository.emitMine(listOf(listing))

        repository.justPublished.value = true

        assertEquals(MyListingsUiState.Content(listOf(listing), justPublished = true), viewModel.uiState.value)
    }

    @Test
    fun extra_publishedShown_clearsMessage() = runTest {
        val viewModel = collectedViewModel()
        repository.emitMine(listOf(listing))
        repository.justPublished.value = true

        viewModel.onEvent(MyListingsEvent.PublishedShown)

        assertEquals(MyListingsUiState.Content(listOf(listing)), viewModel.uiState.value)
        assertEquals(false, repository.justPublished.value)
    }

    @Test
    fun c5_2_noListings_isEmpty() = runTest {
        val viewModel = collectedViewModel()

        repository.emitMine(emptyList())

        assertEquals(MyListingsUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun c9_2_loadingFails_isError() = runTest {
        val viewModel = collectedViewModel()

        repository.failMine()

        assertEquals(MyListingsUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun c9_2_retry_showsLoadingWhileItWaits() = runTest {
        val viewModel = collectedViewModel()
        repository.failMine()
        repository.stopAnswering()

        viewModel.onEvent(MyListingsEvent.Retry)

        assertEquals(MyListingsUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun c9_2_retry_loadsTheListingsAgain() = runTest {
        val viewModel = collectedViewModel()
        repository.failMine()
        repository.emitMine(listOf(listing))

        viewModel.onEvent(MyListingsEvent.Retry)

        assertEquals(MyListingsUiState.Content(listOf(listing)), viewModel.uiState.value)
    }

    @Test
    fun c9_2_comingBackAfterARetry_doesNotShowLoadingAgain() = runTest {
        val viewModel = MyListingsViewModel(repository)
        val screen = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        repository.failMine()
        repository.emitMine(listOf(listing))
        viewModel.onEvent(MyListingsEvent.Retry)
        // The user leaves the screen for longer than the stop timeout, then comes back.
        screen.cancel()
        advanceTimeBy(LONGER_THAN_THE_STOP_TIMEOUT_MILLIS)
        runCurrent()
        // The source is slow to answer the second time.
        repository.stopAnswering()

        val seen = mutableListOf<MyListingsUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.toList(seen) }

        assertEquals(listOf(MyListingsUiState.Content(listOf(listing))), seen)
    }
}

package com.danielfitoussi.swapcard.feed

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
class FeedViewModelTest {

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
    private fun TestScope.collectedViewModel(): FeedViewModel {
        val viewModel = FeedViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun c9_1_beforeTheFirstListings_isLoading() = runTest {
        val viewModel = collectedViewModel()

        assertEquals(FeedUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun m6_1_listings_areShownInTheRepositoryOrder() = runTest {
        val older = listing.copy(id = "2")
        val viewModel = collectedViewModel()

        repository.emit(listOf(listing, older))

        assertEquals(FeedUiState.Content(listOf(listing, older)), viewModel.uiState.value)
    }

    @Test
    fun extra_noListings_isEmpty() = runTest {
        val viewModel = collectedViewModel()

        repository.emit(emptyList())

        assertEquals(FeedUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun c9_2_loadingFails_isError() = runTest {
        val viewModel = collectedViewModel()

        repository.fail()

        assertEquals(FeedUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun c9_2_retry_showsLoadingWhileItWaits() = runTest {
        val viewModel = collectedViewModel()
        repository.fail()
        repository.stopAnswering()

        viewModel.onEvent(FeedEvent.Retry)

        assertEquals(FeedUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun c9_2_retry_loadsTheListingsAgain() = runTest {
        val viewModel = collectedViewModel()
        repository.fail()
        repository.emit(listOf(listing))

        viewModel.onEvent(FeedEvent.Retry)

        assertEquals(FeedUiState.Content(listOf(listing)), viewModel.uiState.value)
    }

    @Test
    fun c9_2_comingBackAfterARetry_doesNotShowLoadingAgain() = runTest {
        val viewModel = FeedViewModel(repository)
        val screen = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        repository.fail()
        repository.emit(listOf(listing))
        viewModel.onEvent(FeedEvent.Retry)
        // The user leaves the Feed for longer than the stop timeout, then comes back.
        screen.cancel()
        advanceTimeBy(LONGER_THAN_THE_STOP_TIMEOUT_MILLIS)
        runCurrent()
        // The source is slow to answer the second time.
        repository.stopAnswering()

        val seen = mutableListOf<FeedUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.toList(seen) }

        assertEquals(listOf(FeedUiState.Content(listOf(listing))), seen)
    }
}

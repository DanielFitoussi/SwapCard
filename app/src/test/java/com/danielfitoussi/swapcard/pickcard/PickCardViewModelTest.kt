package com.danielfitoussi.swapcard.pickcard

import androidx.lifecycle.SavedStateHandle
import com.danielfitoussi.swapcard.domain.CardPage
import com.danielfitoussi.swapcard.domain.CardSourceUnreachableException
import com.danielfitoussi.swapcard.domain.CardVariants
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.FIRST_PAGE
import com.danielfitoussi.swapcard.testing.CHARIZARD
import com.danielfitoussi.swapcard.testing.FakeCardRepository
import com.danielfitoussi.swapcard.testing.FakeChosenCardStore
import com.danielfitoussi.swapcard.testing.PIKACHU
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PickCardViewModelTest {

    private val cards = FakeCardRepository()
    private val store = FakeChosenCardStore()
    private val found = SearchResults.Found(listOf(CHARIZARD, PIKACHU), MoreResults.End)
    private val offered = Versions.Offered(listOf(CardVersion.Normal, CardVersion.Reverse))
    private val reverseChosen = offered.copy(chosen = CardVersion.Reverse)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // uiState only runs while something collects it.
    private fun TestScope.collect(viewModel: PickCardViewModel): Job =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private fun TestScope.collectedViewModel(savedState: SavedStateHandle = SavedStateHandle()) =
        PickCardViewModel(savedState, cards, store).also { collect(it) }

    private fun PickCardViewModel.send(vararg events: PickCardEvent) = events.forEach(::onEvent)

    private fun PickCardViewModel.type(query: String) = send(PickCardEvent.QueryChanged(query))

    private fun TestScope.searchedViewModel(savedState: SavedStateHandle = SavedStateHandle()): PickCardViewModel {
        val viewModel = collectedViewModel(savedState)
        viewModel.type("a")
        advanceUntilIdle()
        return viewModel
    }

    private fun TestScope.openedViewModel(savedState: SavedStateHandle = SavedStateHandle()): PickCardViewModel {
        val viewModel = searchedViewModel(savedState)
        viewModel.send(PickCardEvent.CardTapped(PIKACHU))
        advanceUntilIdle()
        return viewModel
    }

    // The results with no sheet over them.
    private fun results(viewModel: PickCardViewModel): SearchResults {
        val search = viewModel.uiState.value as PickCardUiState.Search
        assertNull(search.choice)
        return search.results
    }

    private fun versions(viewModel: PickCardViewModel) =
        (viewModel.uiState.value as PickCardUiState.Search).choice?.versions

    // Pikachu's sheet, over the results.
    private fun sheet(versions: Versions, results: SearchResults = found) =
        PickCardUiState.Search("a", results, VersionChoice(PIKACHU, versions))

    // Charizard on page 1, Pikachu on page 2, the last.
    private fun twoPages() {
        cards.pages[1] = CardPage(listOf(CHARIZARD), hasMore = true)
        cards.pages[2] = CardPage(listOf(PIKACHU), hasMore = false)
    }

    private fun firstPage(more: MoreResults) = SearchResults.Found(listOf(CHARIZARD), more)

    @Test
    fun c9_1_loadMore_keepsCardsAndShowsLoading() = runTest {
        twoPages()
        val viewModel = searchedViewModel()
        assertEquals(firstPage(MoreResults.Idle), results(viewModel))
        val gate = CompletableDeferred<Unit>()
        cards.searchGates["a"] = gate

        viewModel.send(PickCardEvent.LoadMore)
        runCurrent()
        assertEquals(firstPage(MoreResults.Loading), results(viewModel))
        gate.complete(Unit)
        runCurrent()

        assertEquals(found, results(viewModel))
        assertEquals(listOf("a", "a"), cards.searched)
        assertEquals(listOf(1, 2), cards.searchedPages)
    }

    @Test
    fun c9_2_loadMoreFails_keepsCards() = runTest {
        twoPages()
        listOf(IOException("fake failure"), CardSourceUnreachableException()).forEach { failure ->
            cards.failingPages[2] = failure
            val viewModel = searchedViewModel()

            viewModel.send(PickCardEvent.LoadMore)
            runCurrent()

            assertEquals(firstPage(MoreResults.Failed), results(viewModel))
        }
    }

    @Test
    fun c9_2_retryMore_addsCards() = runTest {
        twoPages()
        cards.failingPages[2] = IOException("fake failure")
        val viewModel = searchedViewModel()
        viewModel.send(PickCardEvent.LoadMore)
        runCurrent()
        cards.failingPages.clear()
        val gate = CompletableDeferred<Unit>()
        cards.searchGates["a"] = gate

        viewModel.send(PickCardEvent.LoadMore)
        runCurrent()
        assertEquals(firstPage(MoreResults.Loading), results(viewModel))
        gate.complete(Unit)
        runCurrent()

        assertEquals(found, results(viewModel))
        assertEquals(listOf(1, 2, 2), cards.searchedPages)
    }

    @Test
    fun extra_loadMore_twice_asksOnce() = runTest {
        twoPages()
        val viewModel = searchedViewModel()
        val gate = CompletableDeferred<Unit>()
        cards.searchGates["a"] = gate

        viewModel.send(PickCardEvent.LoadMore, PickCardEvent.LoadMore)
        gate.complete(Unit)
        runCurrent()

        assertEquals(found, results(viewModel))
        assertEquals(listOf(1, 2), cards.searchedPages)
    }

    @Test
    fun extra_lastPage_asksNoMore() = runTest {
        twoPages()
        val viewModel = searchedViewModel()

        viewModel.send(PickCardEvent.LoadMore)
        runCurrent()
        viewModel.send(PickCardEvent.LoadMore)
        runCurrent()

        assertEquals(found, results(viewModel))
        assertEquals(listOf(1, 2), cards.searchedPages)
    }

    @Test
    fun extra_newSearch_dropsLoadingMore() = runTest {
        twoPages()
        val viewModel = searchedViewModel()
        val gate = CompletableDeferred<Unit>()
        cards.searchGates["a"] = gate
        viewModel.send(PickCardEvent.LoadMore)

        viewModel.type("ab")
        gate.complete(Unit)
        runCurrent()
        assertEquals(SearchResults.Searching, results(viewModel))
        advanceUntilIdle()

        assertEquals(firstPage(MoreResults.Idle), results(viewModel))
    }

    // A second row with the same key would crash the list.
    @Test
    fun extra_sameCardTwice_isShownOnce() = runTest {
        twoPages()
        cards.pages[2] = CardPage(listOf(CHARIZARD, PIKACHU), hasMore = false)
        val viewModel = searchedViewModel()

        viewModel.send(PickCardEvent.LoadMore)
        runCurrent()

        assertEquals(found, results(viewModel))
    }

    @Test
    fun extra_emptyPageWithMore_asksNextPage() = runTest {
        twoPages()
        cards.pages[1] = CardPage(emptyList(), hasMore = true)

        val viewModel = searchedViewModel()

        assertEquals(SearchResults.Found(listOf(PIKACHU), MoreResults.End), results(viewModel))
        assertEquals(listOf(1, 2), cards.searchedPages)
    }

    @Test
    fun m2_2_emptyLastPage_showsNoMatch() = runTest {
        cards.pages[1] = CardPage(emptyList(), hasMore = true)
        cards.pages[2] = CardPage(emptyList(), hasMore = false)

        val viewModel = searchedViewModel()

        assertEquals(SearchResults.NoMatch, results(viewModel))
        assertEquals(listOf(1, 2), cards.searchedPages)
    }

    @Test
    fun extra_emptyPageThenFailure_showsFailure() = runTest {
        cards.pages[1] = CardPage(emptyList(), hasMore = true)
        cards.failingPages[2] = CardSourceUnreachableException()

        val viewModel = searchedViewModel()

        assertEquals(SearchResults.Unreachable, results(viewModel))
    }

    @Test
    fun extra_loadMore_emptyPage_asksNextPage() = runTest {
        twoPages()
        cards.pages[2] = CardPage(emptyList(), hasMore = true)
        cards.pages[3] = CardPage(listOf(PIKACHU), hasMore = false)
        val viewModel = searchedViewModel()

        viewModel.send(PickCardEvent.LoadMore)
        runCurrent()

        assertEquals(found, results(viewModel))
        assertEquals(listOf(1, 2, 3), cards.searchedPages)
    }

    @Test
    fun extra_opening_loadsSets() = runTest {
        collectedViewModel()
        runCurrent()

        assertEquals(1, cards.setLoads)
        assertEquals(emptyList<String>(), cards.searched)
    }

    @Test
    fun extra_typing_keepsSetsLoading() = runTest {
        val gate = CompletableDeferred<Unit>()
        cards.setsGate = gate
        val viewModel = searchedViewModel()

        viewModel.type("ab")
        advanceUntilIdle()
        assertEquals(emptyList<String>(), cards.searched)
        gate.complete(Unit)
        runCurrent()

        assertEquals(found, results(viewModel))
        assertEquals(listOf("ab"), cards.searched)
        assertEquals(1, cards.setLoads)
    }

    @Test
    fun c9_1_searchWhileSetsLoad_showsSearching() = runTest {
        val gate = CompletableDeferred<Unit>()
        cards.setsGate = gate

        val viewModel = searchedViewModel()
        assertEquals(SearchResults.Searching, results(viewModel))
        gate.complete(Unit)
        runCurrent()

        assertEquals(found, results(viewModel))
    }

    @Test
    fun c9_2_setsFailWhileSearchWaits_showsFailure() = runTest {
        val failures = mapOf(
            IOException("fake failure") to SearchResults.Offline,
            CardSourceUnreachableException() to SearchResults.Unreachable
        )
        failures.forEach { (failure, shown) ->
            cards.searched.clear()
            val gate = CompletableDeferred<Unit>()
            cards.setsGate = gate
            cards.setsFailure = failure
            val viewModel = searchedViewModel()

            gate.complete(Unit)
            runCurrent()
            assertEquals(shown, results(viewModel))
            assertEquals(emptyList<String>(), cards.searched)
            viewModel.send(PickCardEvent.Search)
            runCurrent()

            assertEquals(found, results(viewModel))
            assertEquals(listOf("a"), cards.searched)
        }
    }

    @Test
    fun extra_setsFailBeforeSearch_searchAsksAgain() = runTest {
        cards.setsFailure = IOException("fake failure")
        val viewModel = collectedViewModel()
        runCurrent()
        assertEquals(SearchResults.Empty, results(viewModel))

        viewModel.type("a")
        advanceUntilIdle()

        assertEquals(found, results(viewModel))
        assertEquals(listOf("a"), cards.searched)
    }

    @Test
    fun extra_restore_cardOnLaterPage_reopens() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved).send(PickCardEvent.VersionChosen(CardVersion.Reverse))
        twoPages()

        val restored = collectedViewModel(saved)
        advanceUntilIdle()

        assertEquals(sheet(reverseChosen, firstPage(MoreResults.Idle)), restored.uiState.value)
        assertEquals(listOf(PIKACHU.id), cards.askedCards)
        restored.send(PickCardEvent.CloseVersions)
        assertEquals(firstPage(MoreResults.Idle), results(restored))
    }

    @Test
    fun extra_restore_cardRequestFails_thenRetry_reopens() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved).send(PickCardEvent.VersionChosen(CardVersion.Reverse))
        twoPages()
        cards.cardFailure = CardSourceUnreachableException()
        val restored = collectedViewModel(saved)
        advanceUntilIdle()
        assertEquals(SearchResults.Unreachable, results(restored))
        cards.cardFailure = null

        restored.send(PickCardEvent.Search)
        advanceUntilIdle()

        assertEquals(sheet(reverseChosen, firstPage(MoreResults.Idle)), restored.uiState.value)
    }

    @Test
    fun m2_1_search_showsCards() = runTest {
        val viewModel = searchedViewModel()

        assertEquals(PickCardUiState.Search("a", found), viewModel.uiState.value)
        assertEquals(listOf("a"), cards.searched)
        assertEquals(listOf(FIRST_PAGE), cards.searchedPages)
    }

    @Test
    fun m2_1_useCard_writesCardAndVersionToStore() = runTest {
        val viewModel = openedViewModel()

        viewModel.send(PickCardEvent.VersionChosen(CardVersion.Reverse), PickCardEvent.UseCard, PickCardEvent.UseCard)

        assertEquals(listOf(ChosenCard(PIKACHU, CardVersion.Reverse)), store.chosen)
        assertEquals(PickCardUiState.Used, viewModel.uiState.value)
        assertEquals(listOf(PIKACHU.id), cards.askedVariants)
    }

    @Test
    fun m2_2_noResults_showsNoMatch() = runTest {
        cards.cards = emptyList()

        val viewModel = searchedViewModel()

        assertEquals(SearchResults.NoMatch, results(viewModel))
    }

    @Test
    fun extra_useCardWithoutACard_writesNothing() = runTest {
        val viewModel = searchedViewModel()

        viewModel.send(PickCardEvent.UseCard)

        assertEquals(emptyList<ChosenCard>(), store.chosen)
        assertEquals(found, results(viewModel))
    }

    @Test
    fun m3_1_cardWithoutHolo_offersNoHolo() = runTest {
        val viewModel = openedViewModel()

        assertEquals(offered, versions(viewModel))
    }

    @Test
    fun m3_1_versionNotOffered_isIgnored() = runTest {
        val viewModel = openedViewModel()

        viewModel.send(PickCardEvent.VersionChosen(CardVersion.Holo), PickCardEvent.UseCard)

        assertEquals(offered, versions(viewModel))
        assertEquals(emptyList<ChosenCard>(), store.chosen)
    }

    @Test
    fun c9_1_typing_showsSearchingUntilAnswer() = runTest {
        val gate = CompletableDeferred<Unit>()
        cards.searchGates["a"] = gate
        val viewModel = collectedViewModel()

        viewModel.type("a")
        assertEquals(SearchResults.Searching, results(viewModel))
        advanceUntilIdle()
        assertEquals(SearchResults.Searching, results(viewModel))
        gate.complete(Unit)
        runCurrent()

        assertEquals(found, results(viewModel))
    }

    @Test
    fun c9_1_tappedCard_showsLoadingVersions() = runTest {
        cards.variantsGate = CompletableDeferred()

        val viewModel = openedViewModel()

        assertEquals(sheet(Versions.Loading), viewModel.uiState.value)
    }

    @Test
    fun c9_2_unreachable_showsUnreachable() = runTest {
        cards.failure = CardSourceUnreachableException()

        val viewModel = searchedViewModel()

        assertEquals(SearchResults.Unreachable, results(viewModel))
    }

    @Test
    fun c9_2_retry_showsSearchingThenCards() = runTest {
        cards.failure = CardSourceUnreachableException()
        val viewModel = searchedViewModel()
        cards.failure = null
        val gate = CompletableDeferred<Unit>()
        cards.searchGates["a"] = gate

        viewModel.send(PickCardEvent.Search)
        runCurrent()
        assertEquals(SearchResults.Searching, results(viewModel))
        gate.complete(Unit)
        runCurrent()

        assertEquals(found, results(viewModel))
        assertEquals(listOf("a", "a"), cards.searched)
    }

    @Test
    fun c9_2_versionsUnreachable_showsFailure() = runTest {
        val viewModel = searchedViewModel()
        cards.failure = CardSourceUnreachableException()

        viewModel.send(PickCardEvent.CardTapped(PIKACHU))
        runCurrent()

        assertEquals(Versions.Unreachable, versions(viewModel))
    }

    @Test
    fun c9_2_retryVersions_showsLoadingThenVersions() = runTest {
        val viewModel = searchedViewModel()
        cards.failure = CardSourceUnreachableException()
        viewModel.send(PickCardEvent.CardTapped(PIKACHU))
        runCurrent()
        cards.failure = null
        val gate = CompletableDeferred<Unit>()
        cards.variantsGate = gate

        viewModel.send(PickCardEvent.RetryVersions)
        runCurrent()
        assertEquals(Versions.Loading, versions(viewModel))
        gate.complete(Unit)
        runCurrent()

        assertEquals(offered, versions(viewModel))
        assertEquals(listOf(PIKACHU.id, PIKACHU.id), cards.askedVariants)
    }

    @Test
    fun extra_offline_showsOffline() = runTest {
        cards.failure = IOException("fake failure")

        val viewModel = searchedViewModel()

        assertEquals(SearchResults.Offline, results(viewModel))
    }

    @Test
    fun extra_versionsOffline_showsOffline() = runTest {
        val viewModel = searchedViewModel()
        cards.failure = IOException("fake failure")

        viewModel.send(PickCardEvent.CardTapped(PIKACHU))
        runCurrent()

        assertEquals(Versions.Offline, versions(viewModel))
    }

    @Test
    fun extra_blankText_showsEmpty_noSearch() = runTest {
        val viewModel = searchedViewModel()

        viewModel.type("  ")
        advanceUntilIdle()

        assertEquals(PickCardUiState.Search("  ", SearchResults.Empty), viewModel.uiState.value)
        assertEquals(listOf("a"), cards.searched)
    }

    @Test
    fun extra_search_waitsForPause() = runTest {
        val viewModel = collectedViewModel()

        viewModel.type("P")
        advanceTimeBy(SEARCH_PAUSE_MILLIS - 1)
        viewModel.type("Pi")
        advanceTimeBy(SEARCH_PAUSE_MILLIS)
        assertEquals(emptyList<String>(), cards.searched)
        runCurrent()

        assertEquals(listOf("Pi"), cards.searched)
    }

    @Test
    fun extra_searchKey_searchesAtOnce() = runTest {
        val viewModel = collectedViewModel()

        viewModel.type("Pi")
        viewModel.send(PickCardEvent.Search)
        runCurrent()

        assertEquals(listOf("Pi"), cards.searched)
    }

    @Test
    fun extra_newerSearch_ignoresOlderAnswer() = runTest {
        val older = CompletableDeferred<Unit>()
        cards.searchGates["a"] = older
        cards.cardsFor["a"] = listOf(CHARIZARD)
        cards.cardsFor["ab"] = listOf(PIKACHU)
        val viewModel = searchedViewModel()

        viewModel.type("ab")
        advanceUntilIdle()
        older.complete(Unit)
        runCurrent()

        assertEquals(SearchResults.Found(listOf(PIKACHU), MoreResults.End), results(viewModel))
    }

    @Test
    fun extra_sameText_noSecondSearch() = runTest {
        val viewModel = searchedViewModel()

        viewModel.type("a ")
        advanceUntilIdle()

        assertEquals(PickCardUiState.Search("a ", found), viewModel.uiState.value)
        assertEquals(listOf("a"), cards.searched)
    }

    @Test
    fun extra_returningAfterStop_keepsResults() = runTest {
        val viewModel = PickCardViewModel(SavedStateHandle(), cards, store)
        val collector = collect(viewModel)
        viewModel.type("a")
        advanceUntilIdle()

        collector.cancel()
        advanceTimeBy(60_000)
        collect(viewModel)
        advanceUntilIdle()

        assertEquals(found, results(viewModel))
        assertEquals(listOf("a"), cards.searched)
    }

    @Test
    fun extra_closeVersions_returnsToResults() = runTest {
        val viewModel = openedViewModel()

        viewModel.send(PickCardEvent.CloseVersions)

        assertEquals(PickCardUiState.Search("a", found), viewModel.uiState.value)
    }

    @Test
    fun extra_lateVersionsAfterClose_areIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        cards.variantsGate = gate
        val viewModel = openedViewModel()

        viewModel.send(PickCardEvent.CloseVersions)
        gate.complete(Unit)
        runCurrent()

        assertEquals(PickCardUiState.Search("a", found), viewModel.uiState.value)
    }

    @Test
    fun extra_useWithoutVersion_writesNothing() = runTest {
        val viewModel = openedViewModel()

        viewModel.send(PickCardEvent.UseCard)

        assertEquals(emptyList<ChosenCard>(), store.chosen)
        assertEquals(offered, versions(viewModel))
    }

    @Test
    fun extra_restore_showsCardAndVersion() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved).send(PickCardEvent.VersionChosen(CardVersion.Reverse))

        val restored = collectedViewModel(saved)
        advanceUntilIdle()

        assertEquals(sheet(reverseChosen), restored.uiState.value)
    }

    @Test
    fun extra_restore_versionNoLongerOffered_isNotChosen() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved).send(PickCardEvent.VersionChosen(CardVersion.Reverse))
        cards.variants = CardVariants(normal = true, holo = false, reverse = false)

        val restored = collectedViewModel(saved)
        advanceUntilIdle()

        assertEquals(Versions.Offered(listOf(CardVersion.Normal)), versions(restored))
    }

    @Test
    fun extra_restore_cardGone_showsResults() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved)
        cards.cards = listOf(CHARIZARD)

        val restored = collectedViewModel(saved)
        advanceUntilIdle()
        assertEquals(SearchResults.Found(listOf(CHARIZARD), MoreResults.End), results(restored))

        // The card is forgotten: it does not open even once it is back.
        cards.cards = listOf(CHARIZARD, PIKACHU)
        val again = collectedViewModel(saved)
        advanceUntilIdle()

        assertEquals(found, results(again))
    }

    @Test
    fun extra_restore_noMatch_forgetsCard() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved)
        cards.cards = emptyList()
        val restored = collectedViewModel(saved)
        advanceUntilIdle()
        assertEquals(SearchResults.NoMatch, results(restored))

        cards.cards = listOf(CHARIZARD, PIKACHU)
        val again = collectedViewModel(saved)
        advanceUntilIdle()

        assertEquals(found, results(again))
    }

    @Test
    fun extra_restore_versionsFail_thenRetry_keepsVersion() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved).send(PickCardEvent.VersionChosen(CardVersion.Reverse))
        val gate = CompletableDeferred<Unit>()
        cards.variantsGate = gate
        val restored = collectedViewModel(saved)
        advanceUntilIdle()
        // Only the versions fail; the search has already answered.
        cards.failure = CardSourceUnreachableException()
        gate.complete(Unit)
        runCurrent()
        assertEquals(Versions.Unreachable, versions(restored))
        cards.failure = null

        restored.send(PickCardEvent.RetryVersions)
        runCurrent()

        assertEquals(reverseChosen, versions(restored))
    }

    @Test
    fun extra_clearingTextWhileSearching_staysEmpty() = runTest {
        val gate = CompletableDeferred<Unit>()
        cards.searchGates["a"] = gate
        val viewModel = searchedViewModel()
        assertEquals(SearchResults.Searching, results(viewModel))

        viewModel.type("")
        gate.complete(Unit)
        runCurrent()

        assertEquals(PickCardUiState.Search("", SearchResults.Empty), viewModel.uiState.value)
    }

    @Test
    fun extra_restore_sameTextAgain_stillOpensCard() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved)
        val gate = CompletableDeferred<Unit>()
        cards.searchGates["a"] = gate
        val restored = collectedViewModel(saved)

        restored.type("a")
        gate.complete(Unit)
        runCurrent()

        assertEquals(sheet(offered), restored.uiState.value)
    }

    @Test
    fun extra_restore_searchFails_thenRetry_reopensCardAndVersion() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved).send(PickCardEvent.VersionChosen(CardVersion.Reverse))
        cards.failure = IOException("fake failure")
        val restored = collectedViewModel(saved)
        advanceUntilIdle()
        assertEquals(SearchResults.Offline, results(restored))
        cards.failure = null

        restored.send(PickCardEvent.Search)
        advanceUntilIdle()

        assertEquals(sheet(reverseChosen), restored.uiState.value)
    }

    @Test
    fun extra_restore_typingOtherText_doesNotOpenCard() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved)
        cards.searchGates["a"] = CompletableDeferred()
        val restored = collectedViewModel(saved)
        assertEquals(SearchResults.Searching, results(restored))

        restored.type("ab")
        advanceUntilIdle()

        assertEquals(PickCardUiState.Search("ab", found), restored.uiState.value)
    }

    @Test
    fun extra_restore_afterClose_showsResults() = runTest {
        val saved = SavedStateHandle()
        openedViewModel(saved).send(PickCardEvent.CloseVersions)

        val restored = collectedViewModel(saved)
        advanceUntilIdle()

        assertEquals(PickCardUiState.Search("a", found), restored.uiState.value)
    }
}

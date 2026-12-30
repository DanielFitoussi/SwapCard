package com.danielfitoussi.swapcard.pickcard

import androidx.lifecycle.SavedStateHandle
import com.danielfitoussi.swapcard.domain.CardPage
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.testing.CHARIZARD
import com.danielfitoussi.swapcard.testing.FakeCardRepository
import com.danielfitoussi.swapcard.testing.FakeChosenCardStore
import com.danielfitoussi.swapcard.testing.PIKACHU
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * The version sheet while something else happens to the screen under it.
 * The other tests of the sheet are in [PickCardViewModelTest].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PickCardSheetTest {

    private val cards = FakeCardRepository()
    private val viewModel by lazy { PickCardViewModel(SavedStateHandle(), cards, FakeChosenCardStore()) }
    private val reverseChosen = Versions.Offered(
        listOf(CardVersion.Normal, CardVersion.Reverse),
        chosen = CardVersion.Reverse
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        // Charizard on page 1, Pikachu on page 2, the last.
        cards.pages[1] = CardPage(listOf(CHARIZARD), hasMore = true)
        cards.pages[2] = CardPage(listOf(PIKACHU), hasMore = false)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // uiState only runs while something collects it.
    private fun TestScope.collect(): Job =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private fun TestScope.openCharizardAndChooseReverse() {
        viewModel.onEvent(PickCardEvent.QueryChanged("a"))
        advanceUntilIdle()
        viewModel.onEvent(PickCardEvent.CardTapped(CHARIZARD))
        advanceUntilIdle()
        viewModel.onEvent(PickCardEvent.VersionChosen(CardVersion.Reverse))
    }

    private fun sheetOver(results: SearchResults) =
        PickCardUiState.Search("a", results, VersionChoice(CHARIZARD, reverseChosen))

    // The list under the sheet can still ask for more.
    @Test
    fun extra_loadMoreUnderSheet_keepsChoice() = runTest {
        collect()
        openCharizardAndChooseReverse()

        viewModel.onEvent(PickCardEvent.LoadMore)
        advanceUntilIdle()

        val allCards = SearchResults.Found(listOf(CHARIZARD, PIKACHU), MoreResults.End)
        assertEquals(sheetOver(allCards), viewModel.uiState.value)
    }

    @Test
    fun extra_returningAfterStop_keepsSheet() = runTest {
        val collector = collect()
        openCharizardAndChooseReverse()

        collector.cancel()
        advanceTimeBy(60_000)
        collect()
        advanceUntilIdle()

        val firstPage = SearchResults.Found(listOf(CHARIZARD), MoreResults.Idle)
        assertEquals(sheetOver(firstPage), viewModel.uiState.value)
    }
}

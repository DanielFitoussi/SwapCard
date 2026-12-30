package com.danielfitoussi.swapcard.pickcard

import androidx.lifecycle.SavedStateHandle
import com.danielfitoussi.swapcard.domain.CardPage
import com.danielfitoussi.swapcard.domain.CardSourceUnreachableException
import com.danielfitoussi.swapcard.testing.CHARIZARD
import com.danielfitoussi.swapcard.testing.FakeCardRepository
import com.danielfitoussi.swapcard.testing.FakeChosenCardStore
import com.danielfitoussi.swapcard.testing.PIKACHU
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Typing while the card that was open is asked for by its id.
 * The other restore tests are in [PickCardViewModelTest].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PickCardRestoreTest {

    private val cards = FakeCardRepository()
    private val firstPage = PickCardUiState.Search("a ", SearchResults.Found(listOf(CHARIZARD), MoreResults.Idle))

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.collectedViewModel(savedState: SavedStateHandle): PickCardViewModel {
        val viewModel = PickCardViewModel(savedState, cards, FakeChosenCardStore())
        // uiState only runs while something collects it.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    // Pikachu was open and is now on page 2. The space forgets it, so no answer about it may show.
    private fun TestScope.typeSpaceDuringCardRequest(): PickCardViewModel {
        val saved = SavedStateHandle()
        val before = collectedViewModel(saved)
        before.onEvent(PickCardEvent.QueryChanged("a"))
        advanceUntilIdle()
        before.onEvent(PickCardEvent.CardTapped(PIKACHU))
        cards.pages[1] = CardPage(listOf(CHARIZARD), hasMore = true)
        val gate = CompletableDeferred<Unit>()
        cards.cardGate = gate
        val restored = collectedViewModel(saved)
        runCurrent()
        assertEquals(listOf(PIKACHU.id), cards.askedCards)

        restored.onEvent(PickCardEvent.QueryChanged("a "))
        gate.complete(Unit)
        advanceUntilIdle()
        return restored
    }

    @Test
    fun extra_restore_spaceTypedDuringCardRequest_showsResults() = runTest {
        val restored = typeSpaceDuringCardRequest()

        assertEquals(firstPage, restored.uiState.value)
        assertEquals(listOf(PIKACHU.id), cards.askedCards)
    }

    @Test
    fun extra_restore_spaceTypedThenCardRequestFails_showsResults() = runTest {
        cards.cardFailure = CardSourceUnreachableException()

        val restored = typeSpaceDuringCardRequest()

        assertEquals(firstPage, restored.uiState.value)
    }
}

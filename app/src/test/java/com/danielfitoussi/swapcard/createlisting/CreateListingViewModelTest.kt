package com.danielfitoussi.swapcard.createlisting

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardSourceUnreachableException
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.ListingChanges
import com.danielfitoussi.swapcard.domain.ListingField
import com.danielfitoussi.swapcard.domain.ListingFields
import com.danielfitoussi.swapcard.domain.NewListing
import com.danielfitoussi.swapcard.domain.PublishListingUseCase
import com.danielfitoussi.swapcard.testing.CHARIZARD
import com.danielfitoussi.swapcard.testing.FAKE_USER_ID
import com.danielfitoussi.swapcard.testing.FakeCardRepository
import com.danielfitoussi.swapcard.testing.FakeChosenCardStore
import com.danielfitoussi.swapcard.testing.FakeListingRepository
import com.danielfitoussi.swapcard.testing.FakeProfileRepository
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.PIKACHU
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CreateListingViewModelTest {

    private val listings = FakeListingRepository()
    private val cards = FakeCardRepository()
    private val profiles = FakeProfileRepository()
    private var store = FakeChosenCardStore()
    private val savedState = SavedStateHandle()
    private val session = FakeSessionRepository()

    private val chosen = ChosenCard(PIKACHU, CardVersion.Normal)
    private val filled = ListingFields(CardCondition.NearMint, "12.50", "Fine.", "Discord a", true)
    private val empty = ListingFields(null, "", "", "", false)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        profiles.emit("Alex")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newViewModel() = CreateListingViewModel(
        savedState,
        PublishListingUseCase(listings, cards, session, profiles),
        cards,
        store
    )

    // uiState only runs while something collects it.
    private fun TestScope.collectedViewModel(): CreateListingViewModel {
        val viewModel = newViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val CreateListingViewModel.form: CreateListingUiState.Form
        get() = uiState.value as CreateListingUiState.Form

    private fun CreateListingViewModel.type(fields: ListingFields) {
        fields.condition?.let { onEvent(CreateListingEvent.ConditionChanged(it)) }
        onEvent(CreateListingEvent.PriceChanged(fields.price))
        onEvent(CreateListingEvent.DescriptionChanged(fields.description))
        onEvent(CreateListingEvent.ContactChanged(fields.contactDetails))
        onEvent(CreateListingEvent.OpenToTradeChanged(fields.openToTrade))
    }

    private fun CreateListingViewModel.publish() = onEvent(CreateListingEvent.Publish)

    private fun TestScope.filledViewModel(): CreateListingViewModel {
        store.choose(chosen)
        return collectedViewModel().also { it.type(filled) }
    }

    // A card was chosen and then the app was killed: the saved state stays, the store does not.
    private fun killedAfterChoosing() {
        store.choose(chosen)
        newViewModel()
        store = FakeChosenCardStore()
    }

    @Test
    fun m2_1_chosenCard_isShown() = runTest {
        val viewModel = collectedViewModel()
        assertEquals(CardSlot.None, viewModel.form.card)

        store.choose(chosen)

        assertEquals(CardSlot.Chosen(chosen), viewModel.form.card)
    }

    @Test
    fun m4_1_publish_showsPublishingThenPublished() = runTest {
        val viewModel = filledViewModel()
        val gate = CompletableDeferred<Unit>()
        listings.actionGate = gate

        viewModel.publish()

        assertEquals(true, viewModel.form.isPublishing)
        gate.complete(Unit)
        assertEquals(CreateListingUiState.Published, viewModel.uiState.value)
        val changes = ListingChanges(CardCondition.NearMint, 1_250, "Fine.", "Discord a", true)
        assertEquals(listOf(NewListing(chosen, changes, FAKE_USER_ID, "Alex")), listings.published)
    }

    @Test
    fun extra_signedOut_stopsPublishing() = runTest {
        val viewModel = filledViewModel()
        session.logOut()

        viewModel.publish()

        assertEquals(false, viewModel.form.isPublishing)
        assertEquals(emptyList<NewListing>(), listings.published)
    }

    @Test
    fun m4_3_incomplete_keepsInput() = runTest {
        val viewModel = filledViewModel()
        viewModel.onEvent(CreateListingEvent.DescriptionChanged(""))

        viewModel.publish()

        assertEquals(CreateListingError.Incomplete, viewModel.form.error)
        assertEquals(filled.copy(description = ""), viewModel.form.fields)
        assertEquals(false, viewModel.form.isPublishing)
        assertEquals(emptyList<NewListing>(), listings.published)
    }

    @Test
    fun m4_4_invalidPrice_keepsInput() = runTest {
        val viewModel = filledViewModel()
        viewModel.onEvent(CreateListingEvent.PriceChanged("0"))

        viewModel.publish()

        assertEquals(CreateListingError.InvalidPrice, viewModel.form.error)
        assertEquals(filled.copy(price = "0"), viewModel.form.fields)
        assertEquals(false, viewModel.form.isPublishing)
    }

    @Test
    fun m3_2_noCard_showsMessage() = runTest {
        val viewModel = collectedViewModel()
        viewModel.type(filled)

        viewModel.publish()

        assertEquals(CreateListingError.NoCardOrVersion, viewModel.form.error)
        assertNull(viewModel.form.errorField)
        assertEquals(false, viewModel.form.isPublishing)
    }

    @Test
    fun m4_5_offline_keepsInput() = runTest {
        val viewModel = filledViewModel()
        cards.failure = IOException("fake failure")

        viewModel.publish()

        assertEquals(CreateListingError.Offline, viewModel.form.error)
        assertEquals(filled, viewModel.form.fields)
        assertEquals(CardSlot.Chosen(chosen), viewModel.form.card)
        assertEquals(false, viewModel.form.isPublishing)
    }

    @Test
    fun m5_1_unreachable_keepsInput() = runTest {
        val viewModel = filledViewModel()
        cards.failure = CardSourceUnreachableException()

        viewModel.publish()

        assertEquals(CreateListingError.Unreachable, viewModel.form.error)
        assertEquals(filled, viewModel.form.fields)
        assertEquals(false, viewModel.form.isPublishing)
    }

    @Test
    fun m5_2_retry_publishesWithoutRetyping() = runTest {
        val viewModel = filledViewModel()
        cards.failure = CardSourceUnreachableException()
        viewModel.publish()
        cards.failure = null

        viewModel.publish()

        assertEquals(CreateListingUiState.Published, viewModel.uiState.value)
        assertEquals("Fine.", listings.published.single().changes.description)
    }

    @Test
    fun extra_secondTap_isIgnored() = runTest {
        val viewModel = filledViewModel()
        listings.actionGate = CompletableDeferred()

        viewModel.publish()
        viewModel.publish()

        assertEquals(1, listings.published.size)
    }

    @Test
    fun extra_sameErrorTwice_isNewEachTime() = runTest {
        val viewModel = collectedViewModel()
        viewModel.publish()
        val first = viewModel.form.errorId

        viewModel.publish()

        assertEquals(first + 1, viewModel.form.errorId)
    }

    @Test
    fun extra_errorHandled_isRemembered() = runTest {
        val viewModel = collectedViewModel()
        viewModel.publish()

        viewModel.onEvent(CreateListingEvent.ErrorHandled(viewModel.form.errorId))

        assertEquals(viewModel.form.errorId, viewModel.form.handledErrorId)
    }

    @Test
    fun extra_chosenCard_clearsNoCardError() = runTest {
        val viewModel = collectedViewModel()
        viewModel.publish()

        store.choose(chosen)

        assertNull(viewModel.form.error)

        // Any other message stays.
        viewModel.publish()
        store.choose(ChosenCard(CHARIZARD, CardVersion.Holo))
        assertEquals(CreateListingError.Incomplete, viewModel.form.error)
    }

    @Test
    fun extra_incomplete_pointsAtFirstEmptyField() = runTest {
        val viewModel = filledViewModel()
        viewModel.onEvent(CreateListingEvent.DescriptionChanged(""))
        viewModel.onEvent(CreateListingEvent.ContactChanged(""))

        viewModel.publish()

        assertEquals(ListingField.Description, viewModel.form.errorField)
    }

    @Test
    fun extra_invalidPrice_pointsAtPrice() = runTest {
        val viewModel = filledViewModel()
        viewModel.onEvent(CreateListingEvent.PriceChanged("abc"))

        viewModel.publish()

        assertEquals(ListingField.Price, viewModel.form.errorField)
    }

    @Test
    fun extra_typedInput_survivesNewViewModel() = runTest {
        val first = collectedViewModel()
        assertEquals(empty, first.form.fields)
        first.type(filled)

        val second = collectedViewModel()

        assertEquals(filled, second.form.fields)
    }

    @Test
    fun extra_restore_showsRestoringThenCard() = runTest {
        killedAfterChoosing()
        val gate = CompletableDeferred<Unit>()
        cards.cardGate = gate

        val viewModel = collectedViewModel()

        assertEquals(CardSlot.Restoring, viewModel.form.card)
        gate.complete(Unit)
        assertEquals(CardSlot.Chosen(chosen), viewModel.form.card)
        assertEquals(listOf(PIKACHU.id), cards.askedCards)
        assertEquals(listOf(chosen), store.chosen)
    }

    @Test
    fun extra_restore_unreachable_thenRetry_loads() = runTest {
        killedAfterChoosing()
        cards.failure = CardSourceUnreachableException()
        val viewModel = collectedViewModel()
        assertEquals(CardSlot.NotRestored, viewModel.form.card)
        cards.failure = null
        val gate = CompletableDeferred<Unit>()
        cards.cardGate = gate

        viewModel.onEvent(CreateListingEvent.RetryCard)

        assertEquals(CardSlot.Restoring, viewModel.form.card)
        gate.complete(Unit)
        assertEquals(CardSlot.Chosen(chosen), viewModel.form.card)
    }

    @Test
    fun extra_restore_offline_showsNotRestored() = runTest {
        killedAfterChoosing()
        cards.failure = IOException("fake failure")

        val viewModel = collectedViewModel()

        assertEquals(CardSlot.NotRestored, viewModel.form.card)
    }

    @Test
    fun extra_restore_cardGone_isForgotten() = runTest {
        killedAfterChoosing()
        cards.cards = emptyList()

        val viewModel = collectedViewModel()

        assertEquals(CardSlot.None, viewModel.form.card)
        collectedViewModel()
        assertEquals(listOf(PIKACHU.id), cards.askedCards)
    }

    @Test
    fun extra_restore_newChoice_wins() = runTest {
        killedAfterChoosing()
        val gate = CompletableDeferred<Unit>()
        cards.cardGate = gate
        val viewModel = collectedViewModel()
        val other = ChosenCard(CHARIZARD, CardVersion.Holo)

        store.choose(other)
        gate.complete(Unit)

        assertEquals(CardSlot.Chosen(other), viewModel.form.card)
    }

    @Test
    fun extra_restore_retryFailsAgain_showsNotRestored() = runTest {
        killedAfterChoosing()
        cards.failure = IOException("fake failure")
        val viewModel = collectedViewModel()

        viewModel.onEvent(CreateListingEvent.RetryCard)

        assertEquals(CardSlot.NotRestored, viewModel.form.card)
        assertEquals(listOf(PIKACHU.id, PIKACHU.id), cards.askedCards)
    }

    @Test
    fun extra_restore_twice_newChoiceWins() = runTest {
        killedAfterChoosing()
        cards.failure = IOException("fake failure")
        val viewModel = collectedViewModel()
        cards.failure = null
        val gate = CompletableDeferred<Unit>()
        cards.cardGate = gate
        val other = ChosenCard(CHARIZARD, CardVersion.Holo)

        viewModel.onEvent(CreateListingEvent.RetryCard)
        viewModel.onEvent(CreateListingEvent.RetryCard)
        store.choose(other)
        gate.complete(Unit)

        assertEquals(CardSlot.Chosen(other), viewModel.form.card)
    }

    @Test
    fun extra_publishAgain_clearsOldMessage() = runTest {
        val viewModel = filledViewModel()
        viewModel.onEvent(CreateListingEvent.DescriptionChanged(""))
        viewModel.publish()
        viewModel.onEvent(CreateListingEvent.DescriptionChanged("Fine."))
        listings.actionGate = CompletableDeferred()

        viewModel.publish()

        assertEquals(true, viewModel.form.isPublishing)
        assertNull(viewModel.form.error)
        assertNull(viewModel.form.errorField)
    }

    @Test
    fun extra_offlineAfterFieldError_hasNoField() = runTest {
        val viewModel = filledViewModel()
        viewModel.onEvent(CreateListingEvent.DescriptionChanged(""))
        viewModel.publish()
        viewModel.onEvent(CreateListingEvent.DescriptionChanged("Fine."))
        cards.failure = IOException("fake failure")

        viewModel.publish()

        assertEquals(CreateListingError.Offline, viewModel.form.error)
        assertNull(viewModel.form.errorField)
    }

    @Test
    fun extra_published_clearsStore() = runTest {
        val viewModel = filledViewModel()

        viewModel.publish()

        assertNull(store.chosenCard.value)
        // Nothing is left to restore either.
        collectedViewModel()
        assertEquals(emptyList<String>(), cards.askedCards)
    }

    @Test
    fun extra_cleared_clearsStore() = runTest {
        store.choose(chosen)
        val owner = ViewModelStore()
        val factory = viewModelFactory { initializer { newViewModel() } }
        ViewModelProvider.create(owner, factory)[CreateListingViewModel::class]

        owner.clear()

        assertNull(store.chosenCard.value)
    }
}

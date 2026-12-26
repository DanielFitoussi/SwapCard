package com.danielfitoussi.swapcard.editlisting

import androidx.lifecycle.SavedStateHandle
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.EditListingUseCase
import com.danielfitoussi.swapcard.domain.FullListing
import com.danielfitoussi.swapcard.domain.ListingChanges
import com.danielfitoussi.swapcard.domain.ListingFields
import com.danielfitoussi.swapcard.domain.ViewListingUseCase
import com.danielfitoussi.swapcard.testing.FakeListingRepository
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.fullListing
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
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class EditListingViewModelTest {

    private val repository = FakeListingRepository()
    private val session = FakeSessionRepository()
    private val own = fullListing()
    private val filled = ListingFields(
        condition = CardCondition.NearMint,
        price = "120.00",
        description = "Light edge wear, no creases.",
        contactDetails = "Discord alexr",
        openToTrade = true
    )
    private val shown = EditListingUiState.Form(own.listing, filled)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // uiState only runs while something collects it.
    private fun TestScope.collectedViewModel(savedState: SavedStateHandle = SavedStateHandle()): EditListingViewModel {
        val viewModel = EditListingViewModel(
            listingId = "1",
            savedState = savedState,
            viewListing = ViewListingUseCase(repository, session),
            editListing = EditListingUseCase(repository, session)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    private fun answer(full: FullListing?) {
        repository.one.value = Result.success(full)
    }

    private fun failLoad() {
        repository.one.value = Result.failure(IOException("fake failure"))
    }

    private fun EditListingViewModel.send(vararg events: EditListingEvent) = events.forEach(::onEvent)

    private fun TestScope.openedViewModel(): EditListingViewModel {
        answer(own)
        return collectedViewModel()
    }

    @Test
    fun c9_1_beforeAnswer_isLoading() = runTest {
        val viewModel = collectedViewModel()

        assertEquals(EditListingUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun c9_2_failure_thenRetry_loads() = runTest {
        val viewModel = collectedViewModel()
        failLoad()
        assertEquals(EditListingUiState.LoadError, viewModel.uiState.value)

        // The source is slow to answer the second time.
        repository.one.value = null
        viewModel.send(EditListingEvent.Retry)
        assertEquals(EditListingUiState.Loading, viewModel.uiState.value)

        answer(own)
        assertEquals(shown, viewModel.uiState.value)
    }

    @Test
    fun c6_1_form_isFilledFromListing() = runTest {
        val viewModel = openedViewModel()

        assertEquals(shown, viewModel.uiState.value)
        assertEquals(listOf("1"), repository.loadedIds)
    }

    @Test
    fun s2_2_switchOff_isSaved() = runTest {
        val viewModel = openedViewModel()

        viewModel.send(EditListingEvent.OpenToTradeChanged(false), EditListingEvent.Save)

        assertEquals(false, repository.updated.single().openToTrade)
    }

    @Test
    fun c6_1_save_showsSavingThenSaved() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.actionGate = gate
        val viewModel = openedViewModel()
        viewModel.send(EditListingEvent.PriceChanged("99"))
        // Changed on another device after the form was filled.
        answer(own.copy(description = "Changed elsewhere."))

        viewModel.send(EditListingEvent.Save)

        assertEquals(shown.copy(fields = filled.copy(price = "99"), isSaving = true), viewModel.uiState.value)
        gate.complete(Unit)
        assertEquals(EditListingUiState.Saved, viewModel.uiState.value)
        val sent = ListingChanges(CardCondition.NearMint, 9_900, filled.description, filled.contactDetails, true)
        assertEquals(listOf(sent), repository.updated)
        assertEquals(listOf("1"), repository.updatedIds)
    }

    @Test
    fun c6_3_incomplete_keepsInput() = runTest {
        val viewModel = openedViewModel()

        viewModel.send(EditListingEvent.DescriptionChanged(""), EditListingEvent.Save)

        val expected = shown.copy(fields = filled.copy(description = ""), error = EditError.Incomplete, errorId = 1)
        assertEquals(expected, viewModel.uiState.value)
        assertEquals(0, repository.updated.size)
    }

    @Test
    fun extra_invalidPrice_showsError() = runTest {
        val viewModel = openedViewModel()

        viewModel.send(EditListingEvent.PriceChanged("0"), EditListingEvent.Save)

        val expected = shown.copy(fields = filled.copy(price = "0"), error = EditError.InvalidPrice, errorId = 1)
        assertEquals(expected, viewModel.uiState.value)
    }

    @Test
    fun c6_3_sameErrorTwice_isNewEachTime() = runTest {
        val viewModel = openedViewModel()
        viewModel.send(EditListingEvent.DescriptionChanged(""), EditListingEvent.Save)
        val first = viewModel.uiState.value as EditListingUiState.Form

        viewModel.send(EditListingEvent.Save)

        assertEquals(first.copy(errorId = first.errorId + 1), viewModel.uiState.value)
    }

    @Test
    fun c6_2_offlineSave_showsOffline_keepsInput() = runTest {
        repository.actionsFail = true
        val viewModel = openedViewModel()

        viewModel.send(EditListingEvent.PriceChanged("99"), EditListingEvent.Save)

        val expected = shown.copy(fields = filled.copy(price = "99"), error = EditError.Offline, errorId = 1)
        assertEquals(expected, viewModel.uiState.value)
        assertEquals(Result.success(own), repository.one.value)
    }

    @Test
    fun s2_3_offlineSwitch_isNotSaved() = runTest {
        repository.actionsFail = true
        val viewModel = openedViewModel()

        viewModel.send(EditListingEvent.OpenToTradeChanged(false), EditListingEvent.Save)

        val expected = shown.copy(fields = filled.copy(openToTrade = false), error = EditError.Offline, errorId = 1)
        assertEquals(expected, viewModel.uiState.value)
        assertEquals(Result.success(own), repository.one.value)
    }

    @Test
    fun extra_secondSave_isIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.actionGate = gate
        val viewModel = openedViewModel()

        viewModel.send(EditListingEvent.Save, EditListingEvent.Save)

        assertEquals(1, repository.updated.size)
        gate.complete(Unit)
    }

    @Test
    fun extra_listingEmitsAgain_keepsTypedPrice() = runTest {
        val viewModel = openedViewModel()
        viewModel.send(EditListingEvent.PriceChanged("99"))

        answer(own.copy(description = "Changed elsewhere."))

        assertEquals(shown.copy(fields = filled.copy(price = "99")), viewModel.uiState.value)
    }

    @Test
    fun extra_laterLoadFailure_keepsForm() = runTest {
        val viewModel = openedViewModel()

        failLoad()

        assertEquals(shown, viewModel.uiState.value)
    }

    @Test
    fun extra_soldWhileOpen_showsSold() = runTest {
        val viewModel = openedViewModel()

        answer(fullListing(sold = true))

        assertEquals(EditListingUiState.Sold, viewModel.uiState.value)
    }

    @Test
    fun extra_deletedWhileOpen_showsGone() = runTest {
        val viewModel = openedViewModel()

        answer(null)

        assertEquals(EditListingUiState.Gone, viewModel.uiState.value)
    }

    @Test
    fun extra_otherUsersListing_showsGone() = runTest {
        val viewModel = collectedViewModel()

        answer(fullListing(sellerId = "other"))

        assertEquals(EditListingUiState.Gone, viewModel.uiState.value)
    }

    // After a failed load the screen no longer hears of changes, so only the refused Save can tell it.
    private fun TestScope.saveAfterUnheardChange(now: FullListing?): EditListingViewModel {
        val viewModel = openedViewModel()
        failLoad()
        answer(now)
        viewModel.send(EditListingEvent.Save)
        return viewModel
    }

    @Test
    fun extra_refusedSave_soldShowsSold() = runTest {
        val viewModel = saveAfterUnheardChange(fullListing(sold = true))

        assertEquals(EditListingUiState.Sold, viewModel.uiState.value)
    }

    @Test
    fun extra_refusedSave_deletedShowsGone() = runTest {
        val viewModel = saveAfterUnheardChange(null)

        assertEquals(EditListingUiState.Gone, viewModel.uiState.value)
    }

    @Test
    fun extra_refusedSave_notOwnerShowsGone() = runTest {
        val viewModel = saveAfterUnheardChange(fullListing(sellerId = "other"))

        assertEquals(EditListingUiState.Gone, viewModel.uiState.value)
    }

    @Test
    fun extra_typedInput_survivesNewViewModel() = runTest {
        val savedState = SavedStateHandle()
        answer(own)
        collectedViewModel(savedState).send(
            EditListingEvent.ConditionChanged(CardCondition.Damaged),
            EditListingEvent.PriceChanged("99"),
            EditListingEvent.DescriptionChanged("New text"),
            EditListingEvent.ContactChanged("Discord new"),
            EditListingEvent.OpenToTradeChanged(false)
        )

        val restored = collectedViewModel(savedState)

        val typed = ListingFields(CardCondition.Damaged, "99", "New text", "Discord new", false)
        assertEquals(shown.copy(fields = typed), restored.uiState.value)
    }
}

package com.danielfitoussi.swapcard.listingdetails

import com.danielfitoussi.swapcard.domain.DeleteListingUseCase
import com.danielfitoussi.swapcard.domain.FullListing
import com.danielfitoussi.swapcard.domain.ListingAction
import com.danielfitoussi.swapcard.domain.MarkAsSoldUseCase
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

private val AllActions = ListingAction.entries.toSet()

@OptIn(ExperimentalCoroutinesApi::class)
class ListingDetailsViewModelTest {

    private val repository = FakeListingRepository()
    private val session = FakeSessionRepository()
    private val own = fullListing()
    private val shown = ListingDetailsUiState.Content(own, AllActions)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // uiState only runs while something collects it.
    private fun TestScope.collectedViewModel(): ListingDetailsViewModel {
        val viewModel = ListingDetailsViewModel(
            listingId = "1",
            viewListing = ViewListingUseCase(repository, session),
            deleteListing = DeleteListingUseCase(repository, session),
            markAsSold = MarkAsSoldUseCase(repository, session)
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    private fun answer(full: FullListing?) {
        repository.one.value = Result.success(full)
    }

    private fun ListingDetailsViewModel.send(vararg events: ListingDetailsEvent) = events.forEach(::onEvent)

    @Test
    fun c9_1_beforeAnswer_isLoading() = runTest {
        val viewModel = collectedViewModel()

        assertEquals(ListingDetailsUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun m7_1_listing_showsDetailsAndAllowedActions() = runTest {
        val viewModel = collectedViewModel()

        answer(own)

        assertEquals(shown, viewModel.uiState.value)
    }

    @Test
    fun c6_1_editedListing_showsNewValues() = runTest {
        val edited = own.copy(description = "Edited.")
        val viewModel = collectedViewModel()
        answer(own)

        answer(edited)

        assertEquals(ListingDetailsUiState.Content(edited, AllActions), viewModel.uiState.value)
    }

    @Test
    fun m7_2_missingListing_isUnavailable() = runTest {
        val viewModel = collectedViewModel()

        answer(null)

        assertEquals(ListingDetailsUiState.Unavailable, viewModel.uiState.value)
    }

    @Test
    fun c9_2_loadFails_isError() = runTest {
        val viewModel = collectedViewModel()

        repository.one.value = Result.failure(java.io.IOException("fake failure"))

        assertEquals(ListingDetailsUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun c9_2_retry_loadsAgain() = runTest {
        val viewModel = collectedViewModel()
        repository.one.value = Result.failure(java.io.IOException("fake failure"))
        answer(own)

        viewModel.send(ListingDetailsEvent.Retry)

        assertEquals(shown, viewModel.uiState.value)
    }

    @Test
    fun c9_2_retry_showsLoadingWhileItWaits() = runTest {
        val viewModel = collectedViewModel()
        repository.one.value = Result.failure(java.io.IOException("fake failure"))
        repository.one.value = null

        viewModel.send(ListingDetailsEvent.Retry)

        assertEquals(ListingDetailsUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun c7_3_askWhatIsNotAllowed_opensNoDialog() = runTest {
        val other = fullListing(sellerId = "other")
        val viewModel = collectedViewModel()
        answer(other)

        viewModel.send(ListingDetailsEvent.AskDelete, ListingDetailsEvent.AskMarkAsSold)

        assertEquals(ListingDetailsUiState.Content(other, emptySet()), viewModel.uiState.value)
    }

    // The listing changes while the dialog is open, so the use case refuses.
    @Test
    fun c7_3_notTheOwnerAnyMore_deleteReportsFailure() = runTest {
        val other = fullListing(sellerId = "other")
        val viewModel = collectedViewModel()
        answer(own)
        viewModel.send(ListingDetailsEvent.AskDelete)
        answer(other)

        viewModel.send(ListingDetailsEvent.ConfirmDialog)

        val refused = ListingDetailsUiState.Content(other, emptySet(), failed = ListingAction.Delete)
        assertEquals(refused, viewModel.uiState.value)
    }

    @Test
    fun extra_soldMeanwhile_markReportsFailure() = runTest {
        val sold = fullListing(sold = true)
        val viewModel = collectedViewModel()
        answer(own)
        viewModel.send(ListingDetailsEvent.AskMarkAsSold)
        answer(sold)

        viewModel.send(ListingDetailsEvent.ConfirmDialog)

        val refused = ListingDetailsUiState.Content(sold, setOf(ListingAction.Delete))
        assertEquals(refused.copy(failed = ListingAction.MarkAsSold), viewModel.uiState.value)
    }

    @Test
    fun c7_1_askDelete_opensDialog() = runTest {
        val viewModel = collectedViewModel()
        answer(own)

        viewModel.send(ListingDetailsEvent.AskDelete)

        assertEquals(shown.copy(dialog = ListingAction.Delete), viewModel.uiState.value)
    }

    @Test
    fun c7_1_confirmDelete_isDeleted() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.actionGate = gate
        val viewModel = collectedViewModel()
        answer(own)
        viewModel.send(ListingDetailsEvent.AskDelete, ListingDetailsEvent.ConfirmDialog)

        // The store empties the listing before the delete returns.
        answer(null)

        assertEquals(shown.copy(dialog = ListingAction.Delete, isWorking = true), viewModel.uiState.value)
        gate.complete(Unit)
        assertEquals(ListingDetailsUiState.Deleted, viewModel.uiState.value)
    }

    @Test
    fun c7_1_confirmTwiceWhileWorking_deletesOnce() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.actionGate = gate
        val viewModel = collectedViewModel()
        answer(own)

        viewModel.send(ListingDetailsEvent.AskDelete, ListingDetailsEvent.ConfirmDialog)
        viewModel.send(ListingDetailsEvent.ConfirmDialog, ListingDetailsEvent.DismissDialog)

        assertEquals(shown.copy(dialog = ListingAction.Delete, isWorking = true), viewModel.uiState.value)
        assertEquals(listOf("1"), repository.deleted)
        gate.complete(Unit)
        assertEquals(ListingDetailsUiState.Deleted, viewModel.uiState.value)
    }

    @Test
    fun c7_2_deleteFails_keepsListing() = runTest {
        repository.actionsFail = true
        val viewModel = collectedViewModel()
        answer(own)

        viewModel.send(ListingDetailsEvent.AskDelete, ListingDetailsEvent.ConfirmDialog)

        assertEquals(shown.copy(failed = ListingAction.Delete), viewModel.uiState.value)
    }

    @Test
    fun s1_1_markAsSold_showsSold() = runTest {
        val viewModel = collectedViewModel()
        answer(own)

        viewModel.send(ListingDetailsEvent.AskMarkAsSold, ListingDetailsEvent.ConfirmDialog)

        val sold = ListingDetailsUiState.Content(fullListing(sold = true), setOf(ListingAction.Delete))
        assertEquals(sold, viewModel.uiState.value)
    }

    @Test
    fun s1_1_confirmTwiceWhileWorking_marksOnce() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.actionGate = gate
        val viewModel = collectedViewModel()
        answer(own)

        viewModel.send(ListingDetailsEvent.AskMarkAsSold, ListingDetailsEvent.ConfirmDialog)
        viewModel.send(ListingDetailsEvent.ConfirmDialog)

        assertEquals(listOf("1"), repository.markedSold)
        gate.complete(Unit)
    }

    @Test
    fun s1_3_markFails_staysUnsold() = runTest {
        repository.actionsFail = true
        val viewModel = collectedViewModel()
        answer(own)

        viewModel.send(ListingDetailsEvent.AskMarkAsSold, ListingDetailsEvent.ConfirmDialog)

        assertEquals(shown.copy(failed = ListingAction.MarkAsSold), viewModel.uiState.value)
    }

    @Test
    fun extra_dismiss_closesDialog() = runTest {
        val viewModel = collectedViewModel()
        answer(own)

        viewModel.send(ListingDetailsEvent.AskDelete, ListingDetailsEvent.DismissDialog)

        assertEquals(shown, viewModel.uiState.value)
    }

    @Test
    fun extra_failureShown_clearsIt() = runTest {
        repository.actionsFail = true
        val viewModel = collectedViewModel()
        answer(own)
        viewModel.send(ListingDetailsEvent.AskDelete, ListingDetailsEvent.ConfirmDialog)

        viewModel.send(ListingDetailsEvent.FailureShown)

        assertEquals(shown, viewModel.uiState.value)
    }
}

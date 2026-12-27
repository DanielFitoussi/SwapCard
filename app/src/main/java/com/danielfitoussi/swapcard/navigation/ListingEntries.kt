package com.danielfitoussi.swapcard.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.danielfitoussi.swapcard.createlisting.CreateListingNavigation
import com.danielfitoussi.swapcard.createlisting.CreateListingScreen
import com.danielfitoussi.swapcard.createlisting.CreateListingViewModel
import com.danielfitoussi.swapcard.editlisting.EditListingNavigation
import com.danielfitoussi.swapcard.editlisting.EditListingScreen
import com.danielfitoussi.swapcard.editlisting.EditListingViewModel
import com.danielfitoussi.swapcard.listingdetails.ListingDetailsNavigation
import com.danielfitoussi.swapcard.listingdetails.ListingDetailsScreen
import com.danielfitoussi.swapcard.listingdetails.ListingDetailsViewModel
import com.danielfitoussi.swapcard.pickcard.PickCardScreen
import com.danielfitoussi.swapcard.pickcard.PickCardViewModel

// The entries of the screens above the tab roots.

@Composable
private fun ListingDetailsEntry(newViewModel: () -> ListingDetailsViewModel, navigation: ListingDetailsNavigation) {
    val listingDetailsViewModel = viewModel { newViewModel() }
    val uiState by listingDetailsViewModel.uiState.collectAsStateWithLifecycle()
    ListingDetailsScreen(
        uiState = uiState,
        onEvent = listingDetailsViewModel::onEvent,
        navigation = navigation
    )
}

@Composable
private fun EditListingEntry(
    newViewModel: (SavedStateHandle) -> EditListingViewModel,
    navigation: EditListingNavigation
) {
    val editListingViewModel = viewModel { newViewModel(createSavedStateHandle()) }
    val uiState by editListingViewModel.uiState.collectAsStateWithLifecycle()
    EditListingScreen(
        uiState = uiState,
        onEvent = editListingViewModel::onEvent,
        navigation = navigation
    )
}

@Composable
private fun CreateListingEntry(
    newViewModel: (SavedStateHandle) -> CreateListingViewModel,
    navigation: CreateListingNavigation
) {
    val createListingViewModel = viewModel { newViewModel(createSavedStateHandle()) }
    val uiState by createListingViewModel.uiState.collectAsStateWithLifecycle()
    CreateListingScreen(
        uiState = uiState,
        onEvent = createListingViewModel::onEvent,
        navigation = navigation
    )
}

@Composable
private fun PickCardEntry(
    newViewModel: (SavedStateHandle) -> PickCardViewModel,
    onBack: () -> Unit,
    onCardUsed: () -> Unit
) {
    val pickCardViewModel = viewModel { newViewModel(createSavedStateHandle()) }
    val uiState by pickCardViewModel.uiState.collectAsStateWithLifecycle()
    PickCardScreen(
        uiState = uiState,
        onEvent = pickCardViewModel::onEvent,
        onBack = onBack,
        onCardUsed = onCardUsed
    )
}

internal fun EntryProviderScope<NavKey>.listingEntries(navigator: Navigator, factories: ViewModelFactories) {
    entry<ListingDetails> { key ->
        ListingDetailsEntry(
            newViewModel = { factories.newListingDetailsViewModel(key.listingId) },
            navigation = ListingDetailsNavigation(
                onBack = { navigator.goBack() },
                onEdit = { navigator.navigate(EditListing(key.listingId)) },
                onDeleted = { navigator.showMyListings() }
            )
        )
    }
    entry<CreateListing> {
        CreateListingEntry(
            newViewModel = factories.newCreateListingViewModel,
            navigation = CreateListingNavigation(
                onClose = { navigator.goBack() },
                onChooseCard = { navigator.navigate(PickCard) },
                onPublished = { navigator.showMyListings() }
            )
        )
    }
    entry<PickCard> {
        PickCardEntry(
            newViewModel = factories.newPickCardViewModel,
            onBack = { navigator.goBack() },
            onCardUsed = { navigator.close(PickCard) }
        )
    }
    entry<EditListing> { key ->
        EditListingEntry(
            newViewModel = { saved -> factories.newEditListingViewModel(key.listingId, saved) },
            navigation = EditListingNavigation(
                onClose = { navigator.goBack() },
                onSaved = { navigator.close(key) },
                onBackToMyListings = { navigator.showMyListings() }
            )
        )
    }
}

package com.danielfitoussi.swapcard.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.danielfitoussi.swapcard.feed.FeedScreen
import com.danielfitoussi.swapcard.feed.FeedViewModel
import com.danielfitoussi.swapcard.mylistings.MyListingsNavigation
import com.danielfitoussi.swapcard.mylistings.MyListingsScreen
import com.danielfitoussi.swapcard.mylistings.MyListingsViewModel
import com.danielfitoussi.swapcard.profile.ProfileScreen
import com.danielfitoussi.swapcard.profile.ProfileViewModel

// The entries of the three tab roots.

@Composable
private fun FeedEntry(
    newViewModel: () -> FeedViewModel,
    onCreateListing: () -> Unit,
    onOpenListing: (String) -> Unit
) {
    // Scoped to the entry by the ViewModelStore decorator.
    val feedViewModel = viewModel { newViewModel() }
    val uiState by feedViewModel.uiState.collectAsStateWithLifecycle()
    FeedScreen(
        uiState = uiState,
        onEvent = feedViewModel::onEvent,
        onCreateListing = onCreateListing,
        onOpenListing = onOpenListing
    )
}

@Composable
private fun MyListingsEntry(newViewModel: () -> MyListingsViewModel, navigation: MyListingsNavigation) {
    val myListingsViewModel = viewModel { newViewModel() }
    val uiState by myListingsViewModel.uiState.collectAsStateWithLifecycle()
    MyListingsScreen(
        uiState = uiState,
        onEvent = myListingsViewModel::onEvent,
        navigation = navigation
    )
}

@Composable
private fun ProfileEntry(newViewModel: () -> ProfileViewModel, onLogOut: () -> Unit) {
    val profileViewModel = viewModel { newViewModel() }
    val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreen(
        uiState = uiState,
        onEvent = profileViewModel::onEvent,
        onLogOut = onLogOut
    )
}

internal fun EntryProviderScope<NavKey>.tabEntries(navigator: Navigator, factories: ViewModelFactories) {
    entry<Feed> {
        FeedEntry(
            newViewModel = factories.newFeedViewModel,
            onCreateListing = { navigator.navigate(CreateListing) },
            onOpenListing = { listingId -> navigator.navigate(ListingDetails(listingId)) }
        )
    }
    entry<MyListings> {
        MyListingsEntry(
            newViewModel = factories.newMyListingsViewModel,
            navigation = MyListingsNavigation(
                onCreateListing = { navigator.navigate(CreateListing) },
                onOpenListing = { listingId -> navigator.navigate(ListingDetails(listingId)) },
                onEditListing = { listingId -> navigator.navigate(EditListing(listingId)) }
            )
        )
    }
    entry<Profile> {
        ProfileEntry(newViewModel = factories.newProfileViewModel, onLogOut = { navigator.showLoggedOut() })
    }
}

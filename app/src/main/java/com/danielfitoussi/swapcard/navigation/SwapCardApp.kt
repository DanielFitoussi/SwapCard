package com.danielfitoussi.swapcard.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.auth.LoginEvent
import com.danielfitoussi.swapcard.auth.LoginScreen
import com.danielfitoussi.swapcard.auth.SignUpScreen
import com.danielfitoussi.swapcard.createlisting.CreateListingEvent
import com.danielfitoussi.swapcard.createlisting.CreateListingScreen
import com.danielfitoussi.swapcard.editlisting.EditListingNavigation
import com.danielfitoussi.swapcard.editlisting.EditListingScreen
import com.danielfitoussi.swapcard.editlisting.EditListingViewModel
import com.danielfitoussi.swapcard.feed.FeedScreen
import com.danielfitoussi.swapcard.feed.FeedViewModel
import com.danielfitoussi.swapcard.listingdetails.ListingDetailsNavigation
import com.danielfitoussi.swapcard.listingdetails.ListingDetailsScreen
import com.danielfitoussi.swapcard.listingdetails.ListingDetailsViewModel
import com.danielfitoussi.swapcard.mylistings.MyListingsNavigation
import com.danielfitoussi.swapcard.mylistings.MyListingsScreen
import com.danielfitoussi.swapcard.mylistings.MyListingsViewModel
import com.danielfitoussi.swapcard.pickcard.PickCardScreen
import com.danielfitoussi.swapcard.profile.ProfileScreen
import com.danielfitoussi.swapcard.profile.ProfileViewModel
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun SwapCardApp(
    newFeedViewModel: () -> FeedViewModel,
    newMyListingsViewModel: () -> MyListingsViewModel,
    newProfileViewModel: () -> ProfileViewModel,
    newListingDetailsViewModel: (String) -> ListingDetailsViewModel,
    newEditListingViewModel: (String, SavedStateHandle) -> EditListingViewModel
) {
    val state = rememberNavigationState()
    val navigator = remember(state) { Navigator(state) }
    val provider = entryProvider<NavKey> {
        loggedOutEntries(navigator)
        tabEntries(navigator, newFeedViewModel, newMyListingsViewModel, newProfileViewModel)
        listingEntries(navigator, newListingDetailsViewModel, newEditListingViewModel)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (state.showsNavigationBar) {
                SwapCardNavigationBar(selected = state.currentTab, onSelect = navigator::navigate)
            }
        }
    ) { innerPadding ->
        NavDisplay(
            entries = state.toDecoratedEntries(provider),
            onBack = { navigator.goBack() },
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}

private fun EntryProviderScope<NavKey>.loggedOutEntries(navigator: Navigator) {
    entry<Login> {
        LoginScreen(onEvent = { event ->
            when (event) {
                LoginEvent.LogIn -> navigator.showLoggedIn()
                LoginEvent.CreateAccount -> navigator.navigate(SignUp)
            }
        })
    }
    entry<SignUp> {
        SignUpScreen(onEvent = { navigator.showLoggedIn() })
    }
}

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

private fun EntryProviderScope<NavKey>.tabEntries(
    navigator: Navigator,
    newFeedViewModel: () -> FeedViewModel,
    newMyListingsViewModel: () -> MyListingsViewModel,
    newProfileViewModel: () -> ProfileViewModel
) {
    entry<Feed> {
        FeedEntry(
            newViewModel = newFeedViewModel,
            onCreateListing = { navigator.navigate(CreateListing) },
            onOpenListing = { listingId -> navigator.navigate(ListingDetails(listingId)) }
        )
    }
    entry<MyListings> {
        MyListingsEntry(
            newViewModel = newMyListingsViewModel,
            navigation = MyListingsNavigation(
                onCreateListing = { navigator.navigate(CreateListing) },
                onOpenListing = { listingId -> navigator.navigate(ListingDetails(listingId)) },
                onEditListing = { listingId -> navigator.navigate(EditListing(listingId)) }
            )
        )
    }
    entry<Profile> {
        ProfileEntry(newViewModel = newProfileViewModel, onLogOut = { navigator.showLoggedOut() })
    }
}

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

private fun EntryProviderScope<NavKey>.listingEntries(
    navigator: Navigator,
    newListingDetailsViewModel: (String) -> ListingDetailsViewModel,
    newEditListingViewModel: (String, SavedStateHandle) -> EditListingViewModel
) {
    entry<ListingDetails> { key ->
        ListingDetailsEntry(
            newViewModel = { newListingDetailsViewModel(key.listingId) },
            navigation = ListingDetailsNavigation(
                onBack = { navigator.goBack() },
                onEdit = { navigator.navigate(EditListing(key.listingId)) },
                onDeleted = { navigator.showMyListings() }
            )
        )
    }
    entry<CreateListing> {
        CreateListingScreen(onEvent = { event ->
            when (event) {
                CreateListingEvent.ChooseCard -> navigator.navigate(PickCard)
                CreateListingEvent.Publish -> navigator.showMyListings()
            }
        })
    }
    entry<PickCard> {
        PickCardScreen(onEvent = { navigator.goBack() })
    }
    entry<EditListing> { key ->
        EditListingEntry(
            newViewModel = { saved -> newEditListingViewModel(key.listingId, saved) },
            navigation = EditListingNavigation(
                onClose = { navigator.goBack() },
                onSaved = { navigator.close(key) },
                onBackToMyListings = { navigator.showMyListings() }
            )
        )
    }
}

private data class TabItem(val key: NavKey, @param:StringRes val label: Int, @param:DrawableRes val icon: Int)

private val TabItems = listOf(
    TabItem(Feed, R.string.nav_listings, R.drawable.ic_listings),
    TabItem(MyListings, R.string.nav_my_listings, R.drawable.ic_my_listings),
    TabItem(Profile, R.string.nav_profile, R.drawable.ic_profile)
)

@Composable
private fun SwapCardNavigationBar(selected: NavKey, onSelect: (NavKey) -> Unit) {
    NavigationBar {
        TabItems.forEach { item ->
            NavigationBarItem(
                selected = item.key == selected,
                onClick = { onSelect(item.key) },
                // The label under the icon names the item.
                icon = { Icon(painter = painterResource(item.icon), contentDescription = null) },
                label = { Text(text = stringResource(item.label)) }
            )
        }
    }
}

@ThemePreviews
@Composable
private fun SwapCardNavigationBarPreview() {
    PreviewSurface { SwapCardNavigationBar(selected = Feed, onSelect = {}) }
}

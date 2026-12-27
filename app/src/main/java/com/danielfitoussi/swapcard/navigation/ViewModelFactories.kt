package com.danielfitoussi.swapcard.navigation

import androidx.lifecycle.SavedStateHandle
import com.danielfitoussi.swapcard.auth.LoginViewModel
import com.danielfitoussi.swapcard.auth.SessionViewModel
import com.danielfitoussi.swapcard.auth.SignUpViewModel
import com.danielfitoussi.swapcard.createlisting.CreateListingViewModel
import com.danielfitoussi.swapcard.editlisting.EditListingViewModel
import com.danielfitoussi.swapcard.feed.FeedViewModel
import com.danielfitoussi.swapcard.listingdetails.ListingDetailsViewModel
import com.danielfitoussi.swapcard.mylistings.MyListingsViewModel
import com.danielfitoussi.swapcard.pickcard.PickCardViewModel
import com.danielfitoussi.swapcard.profile.ProfileViewModel

// How each entry makes its ViewModel. MainActivity fills these in from the graph.
data class ViewModelFactories(
    val newSessionViewModel: () -> SessionViewModel,
    val newLoginViewModel: () -> LoginViewModel,
    val newSignUpViewModel: () -> SignUpViewModel,
    val newFeedViewModel: () -> FeedViewModel,
    val newMyListingsViewModel: () -> MyListingsViewModel,
    val newProfileViewModel: () -> ProfileViewModel,
    val newListingDetailsViewModel: (String) -> ListingDetailsViewModel,
    val newEditListingViewModel: (String, SavedStateHandle) -> EditListingViewModel,
    val newPickCardViewModel: (SavedStateHandle) -> PickCardViewModel,
    val newCreateListingViewModel: (SavedStateHandle) -> CreateListingViewModel
)

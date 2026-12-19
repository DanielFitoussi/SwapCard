package com.danielfitoussi.swapcard.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// One key per screen (docs/navigation.md section 1).

@Serializable
data object Login : NavKey

@Serializable
data object SignUp : NavKey

@Serializable
data object Feed : NavKey

@Serializable
data class ListingDetails(val listingId: String) : NavKey

@Serializable
data object CreateListing : NavKey

@Serializable
data object PickCard : NavKey

@Serializable
data object MyListings : NavKey

@Serializable
data class EditListing(val listingId: String) : NavKey

@Serializable
data object Profile : NavKey

// The tabs, in the order of the navigation bar.
val TabKeys: List<NavKey> = listOf(Feed, MyListings, Profile)

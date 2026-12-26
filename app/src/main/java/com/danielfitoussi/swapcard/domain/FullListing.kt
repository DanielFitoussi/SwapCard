package com.danielfitoussi.swapcard.domain

// Everything the details screen shows about one listing. There is no login email here (M7.3).
data class FullListing(
    val listing: Listing,
    val sellerId: String,
    val sellerName: String,
    val description: String,
    val contactDetails: String
)

package com.danielfitoussi.swapcard.domain

import kotlinx.coroutines.flow.Flow

interface ListingRepository {
    // Newest first (M6.2).
    fun listings(): Flow<List<Listing>>

    // The signed-in user's own listings, sold ones included, newest first (C5.1).
    fun myListings(): Flow<List<Listing>>
}

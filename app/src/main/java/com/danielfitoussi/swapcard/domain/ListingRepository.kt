package com.danielfitoussi.swapcard.domain

import kotlinx.coroutines.flow.Flow

interface ListingRepository {
    // Newest first (M6.2).
    fun listings(): Flow<List<Listing>>
}

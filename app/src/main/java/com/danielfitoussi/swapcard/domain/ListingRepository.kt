package com.danielfitoussi.swapcard.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

// A listing that passed the publish rules. The repository gives it its id and createdAt.
data class NewListing(
    val card: ChosenCard,
    val changes: ListingChanges,
    val sellerId: String,
    val sellerName: String
)

interface ListingRepository {
    // True from a publish until publishedShown (decisions/0006).
    val justPublished: StateFlow<Boolean>

    // Other users' listings, newest first (M6.2). A sold listing is not among them (S1.2).
    fun listings(): Flow<List<Listing>>

    // The signed-in user's own listings, sold ones included, newest first (C5.1).
    fun myListings(): Flow<List<Listing>>

    // One listing with its details, or null once it is gone (M7.2).
    fun listing(id: String): Flow<FullListing?>

    // These throw IOException when the change could not be saved; nothing changes then.
    suspend fun delete(id: String)

    suspend fun markAsSold(id: String)

    suspend fun update(id: String, changes: ListingChanges)

    suspend fun publish(listing: NewListing)

    fun publishedShown()
}

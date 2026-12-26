package com.danielfitoussi.swapcard.domain

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// What the signed-in user may do with a listing.
enum class ListingAction { Edit, MarkAsSold, Delete }

sealed interface ViewListingResult {
    // Deleted (M7.2), or sold and not the user's own (S1.2).
    data object Unavailable : ViewListingResult
    data class Shown(val listing: FullListing, val allowedActions: Set<ListingAction>) : ViewListingResult
}

@Inject
class ViewListingUseCase(
    private val listings: ListingRepository,
    private val session: SessionRepository
) {
    operator fun invoke(listingId: String): Flow<ViewListingResult> = listings.listing(listingId).map(::view)

    private fun view(full: FullListing?): ViewListingResult {
        if (full == null) return ViewListingResult.Unavailable
        val isOwner = full.sellerId == session.currentUserId()
        return when {
            !isOwner && full.listing.sold -> ViewListingResult.Unavailable
            !isOwner -> ViewListingResult.Shown(full, emptySet())
            // A sold listing cannot be edited or sold again (user decision, EXPERIENCE.md).
            full.listing.sold -> ViewListingResult.Shown(full, setOf(ListingAction.Delete))
            else -> ViewListingResult.Shown(full, ListingAction.entries.toSet())
        }
    }
}

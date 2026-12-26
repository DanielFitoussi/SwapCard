package com.danielfitoussi.swapcard.domain

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.first

sealed interface DeleteListingResult {
    data object Deleted : DeleteListingResult
    data object NotFound : DeleteListingResult
    data object NotOwner : DeleteListingResult
}

@Inject
class DeleteListingUseCase(
    private val listings: ListingRepository,
    private val session: SessionRepository
) {
    // Checked in this order: not found, not the owner. Throws IOException when the delete fails (C7.2).
    suspend operator fun invoke(listingId: String): DeleteListingResult {
        val full = listings.listing(listingId).first()
        return when {
            full == null -> DeleteListingResult.NotFound
            full.sellerId != session.currentUserId() -> DeleteListingResult.NotOwner
            else -> {
                listings.delete(listingId)
                DeleteListingResult.Deleted
            }
        }
    }
}

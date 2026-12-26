package com.danielfitoussi.swapcard.domain

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.first

sealed interface MarkAsSoldResult {
    data object Sold : MarkAsSoldResult
    data object NotFound : MarkAsSoldResult
    data object NotOwner : MarkAsSoldResult
    data object AlreadySold : MarkAsSoldResult
}

@Inject
class MarkAsSoldUseCase(
    private val listings: ListingRepository,
    private val session: SessionRepository
) {
    // Checked in this order: not found, not the owner, already sold. Throws IOException when it fails (S1.3).
    suspend operator fun invoke(listingId: String): MarkAsSoldResult {
        val full = listings.listing(listingId).first()
        return when {
            full == null -> MarkAsSoldResult.NotFound
            full.sellerId != session.currentUserId() -> MarkAsSoldResult.NotOwner
            full.listing.sold -> MarkAsSoldResult.AlreadySold
            else -> {
                listings.markAsSold(listingId)
                MarkAsSoldResult.Sold
            }
        }
    }
}

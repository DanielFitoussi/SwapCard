package com.danielfitoussi.swapcard.domain

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.first

sealed interface EditListingResult {
    data object Saved : EditListingResult
    data object NotFound : EditListingResult
    data object NotOwner : EditListingResult
    data object Sold : EditListingResult
    data object Incomplete : EditListingResult
    data object InvalidPrice : EditListingResult
}

@Inject
class EditListingUseCase(
    private val listings: ListingRepository,
    private val session: SessionRepository
) {
    // Checked in this order: not found, not the owner, sold, then the fields.
    // Throws IOException when the change could not be saved (C6.2).
    suspend operator fun invoke(listingId: String, fields: ListingFields): EditListingResult {
        val full = listings.listing(listingId).first()
        return when {
            full == null -> EditListingResult.NotFound
            full.sellerId != session.currentUserId() -> EditListingResult.NotOwner
            full.listing.sold -> EditListingResult.Sold
            else -> save(listingId, checkListingFields(fields))
        }
    }

    private suspend fun save(listingId: String, check: ListingFieldsCheck): EditListingResult = when (check) {
        ListingFieldsCheck.Incomplete -> EditListingResult.Incomplete
        ListingFieldsCheck.InvalidPrice -> EditListingResult.InvalidPrice
        is ListingFieldsCheck.Valid -> {
            listings.update(listingId, check.changes)
            EditListingResult.Saved
        }
    }
}

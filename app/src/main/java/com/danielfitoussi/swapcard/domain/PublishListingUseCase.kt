package com.danielfitoussi.swapcard.domain

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.first

sealed interface PublishListingResult {
    data object Published : PublishListingResult
    data object NoCardOrVersion : PublishListingResult
    data object Incomplete : PublishListingResult
    data object InvalidPrice : PublishListingResult
}

@Inject
class PublishListingUseCase(
    private val listings: ListingRepository,
    private val cards: CardRepository,
    private val session: SessionRepository,
    private val profiles: ProfileRepository
) {
    // Checked in this order: card and version, the fields, then the card source.
    // Throws CardSourceUnreachableException when the source cannot be reached (M5.1),
    // and another IOException when there is no network (M4.5).
    suspend operator fun invoke(card: ChosenCard?, fields: ListingFields): PublishListingResult =
        if (card == null) PublishListingResult.NoCardOrVersion else publish(card, checkListingFields(fields))

    private suspend fun publish(card: ChosenCard, check: ListingFieldsCheck): PublishListingResult = when (check) {
        ListingFieldsCheck.Incomplete -> PublishListingResult.Incomplete
        ListingFieldsCheck.InvalidPrice -> PublishListingResult.InvalidPrice
        is ListingFieldsCheck.Valid -> publish(card, check.changes)
    }

    // Asking for the card's versions is how the card source is reached.
    private suspend fun publish(card: ChosenCard, changes: ListingChanges): PublishListingResult {
        if (card.version !in cards.variants(card.card.id).versions) return PublishListingResult.NoCardOrVersion
        val sellerName = profiles.profile().first().name
        listings.publish(NewListing(card, changes, session.currentUserId(), sellerName))
        return PublishListingResult.Published
    }
}

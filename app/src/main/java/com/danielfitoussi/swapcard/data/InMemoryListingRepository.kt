package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.FullListing
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingChanges
import com.danielfitoussi.swapcard.domain.ListingRepository
import com.danielfitoussi.swapcard.domain.NewListing
import com.danielfitoussi.swapcard.domain.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.util.UUID

// Sample listings until Room arrives in stage 4. Changes last only as long as the app process.
class InMemoryListingRepository(private val session: SessionRepository) : ListingRepository {
    // Newest first: sorted once here, and a new listing goes to the front.
    private val all = MutableStateFlow(
        (otherSamples + mySamples).sortedByDescending { it.listing.createdAt }
    )

    private val published = MutableStateFlow(false)

    override val justPublished: StateFlow<Boolean> = published.asStateFlow()

    // Other users' listings; a sold one is not among them (S1.2). Nobody signed in sees none (M1).
    override fun listings(): Flow<List<Listing>> = combine(all, session.userId) { stored, me ->
        if (me == null) {
            emptyList()
        } else {
            stored.filter { it.sellerId != me && !it.listing.sold }.map { it.listing }
        }
    }

    override fun myListings(): Flow<List<Listing>> = combine(all, session.userId) { stored, me ->
        stored.filter { it.sellerId == me }.map { it.listing }
    }

    override fun listing(id: String): Flow<FullListing?> = all.map { stored ->
        stored.firstOrNull { it.listing.id == id }
    }

    override suspend fun delete(id: String) {
        all.update { stored -> stored.filterNot { it.listing.id == id } }
    }

    override suspend fun markAsSold(id: String) {
        all.update { stored ->
            stored.map { if (it.listing.id == id) it.copy(listing = it.listing.copy(sold = true)) else it }
        }
    }

    override suspend fun update(id: String, changes: ListingChanges) {
        all.update { stored -> stored.map { if (it.listing.id == id) it.with(changes) else it } }
    }

    override suspend fun publish(listing: NewListing) {
        val full = listing.toFullListing(id = UUID.randomUUID().toString(), createdAt = Instant.now())
        all.update { stored -> listOf(full) + stored }
        published.value = true
    }

    override fun publishedShown() {
        published.value = false
    }

    private fun NewListing.toFullListing(id: String, createdAt: Instant) = FullListing(
        listing = Listing(
            id = id,
            cardName = card.card.name,
            setName = card.card.setName,
            version = card.version,
            condition = changes.condition,
            priceCents = changes.priceCents,
            openToTrade = changes.openToTrade,
            createdAt = createdAt
        ),
        sellerId = sellerId,
        sellerName = sellerName,
        description = changes.description,
        contactDetails = changes.contactDetails
    )

    private fun FullListing.with(changes: ListingChanges) = copy(
        listing = listing.copy(
            condition = changes.condition,
            priceCents = changes.priceCents,
            openToTrade = changes.openToTrade
        ),
        description = changes.description,
        contactDetails = changes.contactDetails
    )
}

private val otherSamples = listOf(
    FullListing(
        listing = Listing(
            id = "sample-pikachu",
            cardName = "Pikachu",
            setName = "Base Set",
            version = CardVersion.Normal,
            condition = CardCondition.LightlyPlayed,
            priceCents = 450,
            openToTrade = false,
            createdAt = Instant.parse("2026-12-20T10:00:00Z")
        ),
        sellerId = "sample-dana",
        sellerName = "Dana Levi",
        description = "Some wear on the corners.",
        contactDetails = "Discord dana"
    ),
    FullListing(
        listing = Listing(
            id = "sample-charizard",
            cardName = "Charizard",
            setName = "Base Set",
            version = CardVersion.Holo,
            condition = CardCondition.NearMint,
            priceCents = 12_000,
            openToTrade = true,
            createdAt = Instant.parse("2026-12-24T10:00:00Z")
        ),
        sellerId = "sample-noa",
        sellerName = "Noa Cohen",
        description = "Light edge wear, no creases.",
        contactDetails = "Discord noa"
    ),
    FullListing(
        listing = Listing(
            id = "sample-eevee",
            cardName = "Eevee",
            setName = "Jungle",
            version = CardVersion.Reverse,
            condition = CardCondition.ModeratelyPlayed,
            priceCents = 275,
            openToTrade = false,
            createdAt = Instant.parse("2026-12-18T10:00:00Z")
        ),
        sellerId = "sample-dana",
        sellerName = "Dana Levi",
        description = "A crease on the back.",
        contactDetails = "Discord dana"
    )
)

// The signed-in user's listings.
private val mySamples = listOf(
    FullListing(
        listing = Listing(
            id = "sample-my-blastoise",
            cardName = "Blastoise",
            setName = "Base Set",
            version = CardVersion.Holo,
            condition = CardCondition.NearMint,
            priceCents = 6_500,
            openToTrade = false,
            createdAt = Instant.parse("2026-12-22T10:00:00Z")
        ),
        sellerId = SAMPLE_USER_ID,
        sellerName = "Alex Rivera",
        description = "Kept in a sleeve since it was pulled.",
        contactDetails = "Discord alexr"
    ),
    FullListing(
        listing = Listing(
            id = "sample-my-snorlax",
            cardName = "Snorlax",
            setName = "Jungle",
            version = CardVersion.Normal,
            condition = CardCondition.LightlyPlayed,
            priceCents = 850,
            openToTrade = false,
            createdAt = Instant.parse("2026-12-15T10:00:00Z"),
            sold = true
        ),
        sellerId = SAMPLE_USER_ID,
        sellerName = "Alex Rivera",
        description = "Small scratch on the front.",
        contactDetails = "Discord alexr"
    )
)

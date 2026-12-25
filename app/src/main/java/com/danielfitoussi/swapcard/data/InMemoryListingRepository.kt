package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.Instant

// Sample listings until Room arrives in stage 4.
class InMemoryListingRepository : ListingRepository {
    private val samples = listOf(
        Listing(
            id = "sample-pikachu",
            cardName = "Pikachu",
            setName = "Base Set",
            version = CardVersion.Normal,
            condition = CardCondition.LightlyPlayed,
            priceCents = 450,
            openToTrade = false,
            createdAt = Instant.parse("2026-12-20T10:00:00Z")
        ),
        Listing(
            id = "sample-charizard",
            cardName = "Charizard",
            setName = "Base Set",
            version = CardVersion.Holo,
            condition = CardCondition.NearMint,
            priceCents = 12_000,
            openToTrade = true,
            createdAt = Instant.parse("2026-12-24T10:00:00Z")
        ),
        Listing(
            id = "sample-eevee",
            cardName = "Eevee",
            setName = "Jungle",
            version = CardVersion.Reverse,
            condition = CardCondition.ModeratelyPlayed,
            priceCents = 275,
            openToTrade = false,
            createdAt = Instant.parse("2026-12-18T10:00:00Z")
        )
    ).sortedByDescending { it.createdAt }

    // Stands for the signed-in user's listings until there is sign-in.
    private val mySamples = listOf(
        Listing(
            id = "sample-my-blastoise",
            cardName = "Blastoise",
            setName = "Base Set",
            version = CardVersion.Holo,
            condition = CardCondition.NearMint,
            priceCents = 6_500,
            openToTrade = false,
            createdAt = Instant.parse("2026-12-22T10:00:00Z")
        ),
        Listing(
            id = "sample-my-snorlax",
            cardName = "Snorlax",
            setName = "Jungle",
            version = CardVersion.Normal,
            condition = CardCondition.LightlyPlayed,
            priceCents = 850,
            openToTrade = false,
            createdAt = Instant.parse("2026-12-15T10:00:00Z"),
            sold = true
        )
    ).sortedByDescending { it.createdAt }

    override fun listings(): Flow<List<Listing>> = flowOf(samples)

    override fun myListings(): Flow<List<Listing>> = flowOf(mySamples)
}

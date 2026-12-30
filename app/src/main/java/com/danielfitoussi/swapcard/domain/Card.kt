package com.danielfitoussi.swapcard.domain

// An official English card from the card source. imageUrl is the image's address without size or
// ending, or null when the source has no image of the card.
data class Card(val id: String, val name: String, val setName: String, val imageUrl: String?)

// One page of search results. hasMore says whether to ask for the next page.
data class CardPage(val cards: List<Card>, val hasMore: Boolean)

// The printings the card source lists for one card. No other version is offered (M3.1).
data class CardVariants(val normal: Boolean, val holo: Boolean, val reverse: Boolean) {
    val versions: List<CardVersion>
        get() = CardVersion.entries.filter(::lists)

    private fun lists(version: CardVersion) = when (version) {
        CardVersion.Normal -> normal
        CardVersion.Holo -> holo
        CardVersion.Reverse -> reverse
    }
}

// What a seller picked for a new listing.
data class ChosenCard(val card: Card, val version: CardVersion)

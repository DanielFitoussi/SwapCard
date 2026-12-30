package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardPage
import com.danielfitoussi.swapcard.domain.CardRepository
import com.danielfitoussi.swapcard.domain.CardVariants

// Sample cards until TCGdex arrives in stage 4.
class InMemoryCardRepository : CardRepository {
    override suspend fun card(cardId: String): Card? = samples.keys.firstOrNull { it.id == cardId }

    // The few samples fit on the first page.
    override suspend fun search(name: String, page: Int): CardPage =
        CardPage(samples.keys.filter { it.name.contains(name, ignoreCase = true) }, hasMore = false)

    override suspend fun variants(cardId: String): CardVariants =
        samples.entries.firstOrNull { it.key.id == cardId }?.value
            ?: CardVariants(normal = false, holo = false, reverse = false)
}

private val samples = mapOf(
    Card("base1-4", "Charizard", "Base Set") to CardVariants(normal = false, holo = true, reverse = false),
    Card("base1-58", "Pikachu", "Base Set") to CardVariants(normal = true, holo = false, reverse = true),
    Card("base1-2", "Blastoise", "Base Set") to CardVariants(normal = false, holo = true, reverse = false),
    Card("base2-51", "Eevee", "Jungle") to CardVariants(normal = true, holo = false, reverse = true),
    Card("base2-11", "Snorlax", "Jungle") to CardVariants(normal = true, holo = true, reverse = false)
)

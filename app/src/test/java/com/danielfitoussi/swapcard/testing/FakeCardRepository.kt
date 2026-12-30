package com.danielfitoussi.swapcard.testing

import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardPage
import com.danielfitoussi.swapcard.domain.CardRepository
import com.danielfitoussi.swapcard.domain.CardVariants
import kotlinx.coroutines.CompletableDeferred
import java.io.IOException

val PIKACHU = Card("base1-58", "Pikachu", "Base Set")
val CHARIZARD = Card("base1-4", "Charizard", "Base Set")

// Answers at once unless a test sets a gate or a failure.
class FakeCardRepository : CardRepository {
    // What card, search and variants were asked for.
    val askedCards = mutableListOf<String>()
    val searched = mutableListOf<String>()
    val searchedPages = mutableListOf<Int>()
    val askedVariants = mutableListOf<String>()

    // What search answers, and what it answers for one name instead.
    var cards = listOf(CHARIZARD, PIKACHU)
    val cardsFor = mutableMapOf<String, List<Card>>()

    // A card without Holo, as Pikachu is in EXPERIENCE.md.
    var variants = CardVariants(normal = true, holo = false, reverse = true)

    var failure: IOException? = null
    val searchGates = mutableMapOf<String, CompletableDeferred<Unit>>()
    var variantsGate: CompletableDeferred<Unit>? = null
    var cardGate: CompletableDeferred<Unit>? = null

    override suspend fun card(cardId: String): Card? {
        askedCards += cardId
        cardGate?.await()
        failure?.let { throw it }
        return cards.firstOrNull { it.id == cardId }
    }

    override suspend fun search(name: String, page: Int): CardPage {
        searched += name
        searchedPages += page
        searchGates[name]?.await()
        failure?.let { throw it }
        return CardPage(cardsFor[name] ?: cards, hasMore = false)
    }

    override suspend fun variants(cardId: String): CardVariants {
        askedVariants += cardId
        variantsGate?.await()
        failure?.let { throw it }
        return variants
    }
}

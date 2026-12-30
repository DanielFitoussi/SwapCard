package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.data.remote.CARDS_PER_PAGE
import com.danielfitoussi.swapcard.data.remote.CardBriefDto
import com.danielfitoussi.swapcard.data.remote.CardDto
import com.danielfitoussi.swapcard.data.remote.TcgdexApi
import com.danielfitoussi.swapcard.data.remote.VariantsDto
import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardPage
import com.danielfitoussi.swapcard.domain.CardRepository
import com.danielfitoussi.swapcard.domain.CardVariants
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// The cards of TCGdex. Nothing is stored but the set list, in memory until the app closes (D6).
class CardRepositoryImpl(private val api: TcgdexApi) : CardRepository {

    private class CardSets(val namesById: Map<String, String>, val pocketIds: List<String>)

    private val setsLock = Mutex()
    private var loadedSets: CardSets? = null

    override suspend fun loadSets() {
        cardSets()
    }

    override suspend fun card(cardId: String): Card? = api.card(cardId)?.toCard()

    override suspend fun search(name: String, page: Int): CardPage {
        val sets = cardSets()
        val found = api.cards(name, page, hiddenSetIds = sets.pocketIds)
        return CardPage(found.mapNotNull { it.toCard(sets.namesById) }, hasMore = found.size == CARDS_PER_PAGE)
    }

    override suspend fun variants(cardId: String): CardVariants =
        (api.card(cardId)?.variants ?: VariantsDto()).toCardVariants()

    // Kept only when both lists arrive, so a search after a failure asks for them again.
    private suspend fun cardSets(): CardSets = setsLock.withLock {
        loadedSets ?: askForSets().also { loadedSets = it }
    }

    private suspend fun askForSets(): CardSets = coroutineScope {
        val all = async { api.sets() }
        val pocket = async { api.pocketSets() }
        CardSets(all.await().associate { it.id to it.name }, pocket.await().map { it.id })
    }
}

private fun CardDto.toCard() = Card(id, name, set.name, image)

// Null for a set that is not in the list, one released after it was loaded: no card shows a wrong set.
private fun CardBriefDto.toCard(setNames: Map<String, String>): Card? =
    setNames[id.removeSuffix("-$localId")]?.let { setName -> Card(id, name, setName, image) }

private fun VariantsDto.toCardVariants() = CardVariants(normal, holo, reverse)

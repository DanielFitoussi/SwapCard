package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.ChosenCardStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Lasts only as long as the app process (decisions/0007).
class InMemoryChosenCardStore : ChosenCardStore {
    private val chosen = MutableStateFlow<ChosenCard?>(null)

    override val chosenCard: StateFlow<ChosenCard?> = chosen.asStateFlow()

    override fun choose(card: ChosenCard) {
        chosen.value = card
    }

    override fun clear() {
        chosen.value = null
    }
}

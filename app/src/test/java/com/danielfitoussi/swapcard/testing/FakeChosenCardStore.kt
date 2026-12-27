package com.danielfitoussi.swapcard.testing

import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.ChosenCardStore
import kotlinx.coroutines.flow.MutableStateFlow

class FakeChosenCardStore : ChosenCardStore {
    // Every card that was chosen.
    val chosen = mutableListOf<ChosenCard>()

    override val chosenCard = MutableStateFlow<ChosenCard?>(null)

    override fun choose(card: ChosenCard) {
        chosen += card
        chosenCard.value = card
    }

    override fun clear() {
        chosenCard.value = null
    }
}

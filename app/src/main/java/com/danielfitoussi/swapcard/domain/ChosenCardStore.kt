package com.danielfitoussi.swapcard.domain

import kotlinx.coroutines.flow.StateFlow

// The card picked for the listing being created. Pick card writes it and Create listing reads it
// (docs/navigation.md section 1). It is not listing data until the listing is published.
interface ChosenCardStore {
    val chosenCard: StateFlow<ChosenCard?>

    fun choose(card: ChosenCard)

    fun clear()
}

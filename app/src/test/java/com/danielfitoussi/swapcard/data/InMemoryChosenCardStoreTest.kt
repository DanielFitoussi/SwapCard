package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.testing.PIKACHU
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryChosenCardStoreTest {

    private val store = InMemoryChosenCardStore()
    private val chosen = ChosenCard(PIKACHU, CardVersion.Reverse)

    @Test
    fun m2_1_choose_isReadBack() {
        store.choose(chosen)

        assertEquals(chosen, store.chosenCard.value)
    }

    @Test
    fun extra_clear_removesTheCard() {
        store.choose(chosen)

        store.clear()

        assertNull(store.chosenCard.value)
    }
}

package com.danielfitoussi.swapcard.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CardVariantsTest {

    @Test
    fun m3_1_noHolo_isNotOffered() {
        val variants = CardVariants(normal = true, holo = false, reverse = true)

        assertEquals(listOf(CardVersion.Normal, CardVersion.Reverse), variants.versions)
    }

    @Test
    fun m3_1_noNormal_isNotOffered() {
        val variants = CardVariants(normal = false, holo = true, reverse = false)

        assertEquals(listOf(CardVersion.Holo), variants.versions)
    }

    @Test
    fun m3_1_allVariants_offeredInOrder() {
        val variants = CardVariants(normal = true, holo = true, reverse = true)

        assertEquals(listOf(CardVersion.Normal, CardVersion.Holo, CardVersion.Reverse), variants.versions)
    }
}

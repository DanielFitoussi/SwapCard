package com.danielfitoussi.swapcard.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CardImageSizeTest {

    private val charizard = "https://assets.tcgdex.net/en/base/base1/4"

    @Test
    fun extra_low_addsLowWebp() {
        assertEquals("https://assets.tcgdex.net/en/base/base1/4/low.webp", CardImageSize.Low.addressOf(charizard))
    }

    @Test
    fun extra_high_addsHighWebp() {
        assertEquals("https://assets.tcgdex.net/en/base/base1/4/high.webp", CardImageSize.High.addressOf(charizard))
    }

    @Test
    fun extra_noAddress_staysNull() {
        assertNull(CardImageSize.Low.addressOf(null))
        assertNull(CardImageSize.High.addressOf(null))
    }
}

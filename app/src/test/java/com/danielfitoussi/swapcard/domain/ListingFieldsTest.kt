package com.danielfitoussi.swapcard.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class ListingFieldsTest {

    private val fields = ListingFields(CardCondition.NearMint, "12", "Fine.", "Discord a", true)

    @Test
    fun c6_3_emptyComesBeforePrice() {
        val both = fields.copy(price = "abc", contactDetails = "")

        assertEquals(ListingFieldsCheck.Incomplete, checkListingFields(both))
        assertEquals(ListingFieldsCheck.Incomplete, checkListingFields(fields.copy(price = " ")))
        assertEquals(ListingFieldsCheck.Incomplete, checkListingFields(fields.copy(condition = null)))
        assertEquals(ListingFieldsCheck.InvalidPrice, checkListingFields(fields.copy(price = "abc")))
    }

    @Test
    fun extra_firstEmptyField_followsFormOrder() {
        val empty = ListingFields(null, "", " ", "", false)

        assertEquals(ListingField.Condition, firstEmptyField(empty))
        assertEquals(ListingField.Price, firstEmptyField(empty.copy(condition = CardCondition.Damaged)))
        assertEquals(ListingField.Description, firstEmptyField(fields.copy(description = " ", contactDetails = "")))
        assertEquals(ListingField.Contact, firstEmptyField(fields.copy(contactDetails = "")))
        assertNull(firstEmptyField(fields))
    }

    @Test
    fun extra_priceText_parsesToCents() {
        assertEquals(1_200L, parsePriceCents("12"))
        assertEquals(1_250L, parsePriceCents("12.5"))
        assertEquals(1_250L, parsePriceCents(" 12.50 "))
        assertEquals(1L, parsePriceCents("0.01"))
        assertEquals(999_999_999L, parsePriceCents("9999999.99"))
        assertEquals(150L, parsePriceCents("1,50"))
        assertEquals(1_250L, parsePriceCents("12,5"))
    }

    @Test
    fun extra_leadingZero_priceIsDollars() {
        assertEquals(2_200L, parsePriceCents("022"))
    }

    @Test
    fun extra_badPrice_isInvalid() {
        val notPrices = listOf("0", "0,00", "-5", "abc", "$5", "12.", "12,", ".5", ",5", "12345678")
        val grouped = listOf("1,234.50", "1.234,50", "1 234")
        val tooManyDecimals = listOf("1.234", "1,234")
        (notPrices + grouped + tooManyDecimals).forEach {
            assertNull(it, parsePriceCents(it))
        }
    }

    @Test
    fun extra_prefill_ignoresPhoneLanguage() {
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)

            assertEquals("120.00", formatPriceInput(12_000))
            assertEquals("1234567.05", formatPriceInput(123_456_705))
        } finally {
            Locale.setDefault(before)
        }
    }

    @Test
    fun extra_prefill_isAcceptedByParser() {
        listOf(1L, 450L, 12_000L, 123_456_705L).forEach {
            assertEquals(it, parsePriceCents(formatPriceInput(it)))
        }
    }
}

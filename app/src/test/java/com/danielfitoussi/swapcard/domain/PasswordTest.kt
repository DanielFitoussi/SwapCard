package com.danielfitoussi.swapcard.domain

import org.junit.Assert.assertFalse
import org.junit.Test

class PasswordTest {

    @Test
    fun extra_toString_hidesValue() {
        val typed = "x".repeat(8)

        assertFalse(Password(typed).toString().contains(typed))
    }
}

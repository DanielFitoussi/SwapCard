package com.danielfitoussi.swapcard.domain

import com.danielfitoussi.swapcard.testing.FakeProfileRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveProfileUseCaseTest {

    private val repository = FakeProfileRepository()
    private val saveProfile = SaveProfileUseCase(repository)

    @Test
    fun c8_2_blankName_isNotSaved() = runTest {
        val saved = saveProfile("   ")

        assertFalse(saved)
        assertEquals(0, repository.saveCalls)
    }

    @Test
    fun extra_spacesAroundTheName_areTrimmed() = runTest {
        val saved = saveProfile("  Sam Lee  ")

        assertTrue(saved)
        assertEquals(listOf("Sam Lee"), repository.savedNames)
    }
}

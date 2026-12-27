package com.danielfitoussi.swapcard.domain

import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.SignUpCall
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SignUpUseCaseTest {

    private val session = FakeSessionRepository(signedInAs = null)
    private val signUp = SignUpUseCase(session)
    private val password = Password("x".repeat(8))

    private fun assertInvalid(field: AccountField, result: SignUpResult) {
        assertEquals(SignUpResult.InvalidDetails(field), result)
        assertEquals(emptyList<SignUpCall>(), session.signUps)
    }

    @Test
    fun c1_1_validDetails_signsUpWithTheName() = runTest {
        assertEquals(SignUpResult.SignedUp, signUp("Sam", "sam@example.com", password))

        assertEquals(listOf(SignUpCall("Sam", "sam@example.com", password)), session.signUps)
    }

    @Test
    fun c1_2_blankName_isInvalid() = runTest {
        assertInvalid(AccountField.Name, signUp("  ", "sam@example.com", password))
    }

    @Test
    fun c1_2_badEmail_isInvalid() = runTest {
        for (email in listOf("", "sam", "sam@example", "sam @example.com", "@example.com")) {
            assertInvalid(AccountField.Email, signUp("Sam", email, password))
        }
    }

    @Test
    fun c1_2_fiveCharacters_isInvalid() = runTest {
        assertInvalid(AccountField.Password, signUp("Sam", "sam@example.com", Password("x".repeat(5))))
    }

    @Test
    fun c1_2_sixCharacters_isValid() = runTest {
        val shortest = Password("x".repeat(6))

        assertEquals(SignUpResult.SignedUp, signUp("Sam", "sam@example.com", shortest))
    }

    @Test
    fun c1_3_usedEmail_isRefused() = runTest {
        session.accepts = false

        assertEquals(SignUpResult.EmailUsed, signUp("Sam", "sam@example.com", password))
    }

    @Test
    fun extra_nameAndEmailTrimmed_passwordNot() = runTest {
        val spaced = Password(" " + "x".repeat(6) + " ")

        signUp(" Sam ", " sam@example.com ", spaced)

        assertEquals(listOf(SignUpCall("Sam", "sam@example.com", spaced)), session.signUps)
    }
}

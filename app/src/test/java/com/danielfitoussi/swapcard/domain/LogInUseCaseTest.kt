package com.danielfitoussi.swapcard.domain

import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LogInUseCaseTest {

    private val session = FakeSessionRepository(signedInAs = null)
    private val logIn = LogInUseCase(session)
    private val password = Password("x".repeat(8))

    @Test
    fun c2_1_correctDetails_logsIn() = runTest {
        assertEquals(LogInResult.LoggedIn, logIn("sam@example.com", password))

        assertEquals(listOf("sam@example.com" to password), session.logIns)
    }

    @Test
    fun c2_2_wrongDetails_isRefused() = runTest {
        session.accepts = false

        assertEquals(LogInResult.WrongDetails, logIn("sam@example.com", password))
    }

    @Test
    fun c2_2_emptyEmail_isNotSent() = runTest {
        assertEquals(LogInResult.EmptyField(AccountField.Email), logIn("  ", password))

        assertEquals(0, session.logIns.size)
    }

    @Test
    fun c2_2_emptyPassword_isNotSent() = runTest {
        assertEquals(LogInResult.EmptyField(AccountField.Password), logIn("sam@example.com", Password("")))

        assertEquals(0, session.logIns.size)
    }

    @Test
    fun extra_emailIsTrimmed_passwordIsNot() = runTest {
        val spaced = Password(" " + "x".repeat(6) + " ")

        logIn(" sam@example.com ", spaced)

        assertEquals(listOf("sam@example.com" to spaced), session.logIns)
    }
}

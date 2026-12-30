package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.Password
import com.danielfitoussi.swapcard.testing.allowChanges
import com.danielfitoussi.swapcard.testing.failsWithIOException
import com.danielfitoussi.swapcard.testing.refuseChangesTo
import com.danielfitoussi.swapcard.testing.testDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// Sign up saves the name in the real database.
@RunWith(RobolectricTestRunner::class)
class InMemorySessionRepositoryTest {

    private val database = testDatabase()
    private val session = InMemorySessionRepository(database.profileDao())
    private val password = Password("x".repeat(8))
    private val other = Password("y".repeat(8))

    @After
    fun close() = database.close()

    private suspend fun signUpAndLogOut(email: String) {
        session.signUp("Sam", email, password)
        session.logOut()
    }

    @Test
    fun c1_1_newAccount_isSignedIn() = runTest {
        assertTrue(session.signUp("Sam", "sam@example.com", password))

        assertNotNull(session.currentUserId())
    }

    @Test
    fun c1_1_signUp_savesTheName() = runTest {
        session.signUp("Sam", "sam@example.com", password)

        val profile = database.profileDao().profile(session.currentUserId().orEmpty()).first()
        assertEquals("Sam", profile?.name)
    }

    // The name is saved before the user id changes: when the save fails, nobody is signed in.
    @Test
    fun extra_nameNotSaved_emailStaysFree() = runTest {
        database.refuseChangesTo("profiles")
        assertTrue(failsWithIOException { session.signUp("Sam", "sam@example.com", password) })
        assertNull(session.currentUserId())

        database.allowChanges()

        assertTrue(session.signUp("Sam", "sam@example.com", password))
    }

    @Test
    fun c1_3_sameEmailOtherCase_isRefused() = runTest {
        signUpAndLogOut("sam@example.com")

        assertFalse(session.signUp("Other", "SAM@Example.com", other))

        assertNull(session.currentUserId())
    }

    @Test
    fun c2_1_newAccount_logsInWithItsPassword() = runTest {
        session.signUp("Sam", "sam@example.com", password)
        val userId = session.currentUserId()
        session.logOut()

        assertTrue(session.logIn("SAM@Example.com", password))

        assertEquals(userId, session.currentUserId())
    }

    @Test
    fun extra_sampleAccount_refusesEmptyPassword() = runTest {
        assertFalse(session.logIn(SAMPLE_EMAIL, Password("")))

        assertNull(session.currentUserId())
    }

    @Test
    fun c2_2_wrongPassword_isRefused() = runTest {
        signUpAndLogOut("sam@example.com")

        assertFalse(session.logIn("sam@example.com", other))

        assertNull(session.currentUserId())
    }

    @Test
    fun c2_2_unknownEmail_isRefused() = runTest {
        assertFalse(session.logIn("nobody@example.com", password))

        assertNull(session.currentUserId())
    }

    @Test
    fun c4_1_logOut_hasNoUser() = runTest {
        session.logIn(SAMPLE_EMAIL, password)
        assertEquals(SAMPLE_USER_ID, session.currentUserId())

        session.logOut()

        assertNull(session.currentUserId())
    }
}

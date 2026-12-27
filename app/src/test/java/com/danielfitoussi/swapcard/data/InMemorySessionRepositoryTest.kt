package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.Password
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InMemorySessionRepositoryTest {

    private val names = InMemoryProfileNames()
    private val session = InMemorySessionRepository(names)
    private val password = Password("x".repeat(8))
    private val other = Password("y".repeat(8))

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
    fun c1_1_nameIsStoredWhenUserIdChanges() = runTest {
        val seen = mutableListOf<String?>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            session.userId.filterNotNull().collect { seen += names.byUserId.value[it] }
        }

        session.signUp("Sam", "sam@example.com", password)

        assertEquals(listOf<String?>("Sam"), seen)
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

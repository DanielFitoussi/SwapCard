package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.data.local.ProfileEntity
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.drop
import com.danielfitoussi.swapcard.testing.failsWithIOException
import com.danielfitoussi.swapcard.testing.refuseChangesTo
import com.danielfitoussi.swapcard.testing.testDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// On real SQLite, starting from the sample profiles.
@RunWith(RobolectricTestRunner::class)
class ProfileRepositoryImplTest {

    private var database = testDatabase()

    private fun repositoryOf(userId: String?) =
        ProfileRepositoryImpl(database.profileDao(), FakeSessionRepository(signedInAs = userId))

    private suspend fun nameOf(userId: String?) = repositoryOf(userId).profile().first().name

    @After
    fun close() = database.close()

    @Test
    fun c8_1_reopenedDatabase_keepsName() = runTest {
        repositoryOf(SAMPLE_USER_ID).saveName("Lex")

        database.close()
        database = testDatabase()

        assertEquals("Lex", nameOf(SAMPLE_USER_ID))
    }

    @Test
    fun c8_3_failedSave_keepsOldName() = runTest {
        nameOf(SAMPLE_USER_ID)
        database.refuseChangesTo("profiles")

        assertTrue(failsWithIOException { repositoryOf(SAMPLE_USER_ID).saveName("Lex") })

        assertEquals("Alex Rivera", nameOf(SAMPLE_USER_ID))
    }

    @Test
    fun extra_newAccount_hasItsOwnName() = runTest {
        database.profileDao().insert(ProfileEntity("new", "Sam", pictureUrl = null))

        repositoryOf("new").saveName("Sammy")

        assertEquals("Sammy", nameOf("new"))
        assertEquals("Alex Rivera", nameOf(SAMPLE_USER_ID))
    }

    @Test
    fun extra_signedOut_hasNoNameAndSavesNothing() = runTest {
        repositoryOf(null).saveName("Sam")

        assertEquals("", nameOf(null))
        assertEquals("Alex Rivera", nameOf(SAMPLE_USER_ID))
    }

    @Test
    fun extra_failedRead_isIOException() = runTest {
        nameOf(SAMPLE_USER_ID)
        database.drop("profiles")

        assertTrue(failsWithIOException { nameOf(SAMPLE_USER_ID) })
    }
}

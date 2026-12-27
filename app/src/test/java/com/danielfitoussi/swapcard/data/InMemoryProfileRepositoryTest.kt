package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InMemoryProfileRepositoryTest {

    private val names = InMemoryProfileNames()

    private fun repositoryOf(userId: String?) =
        InMemoryProfileRepository(names, FakeSessionRepository(signedInAs = userId))

    @Test
    fun extra_signedOut_hasNoNameAndSavesNothing() = runTest {
        val before = names.byUserId.value

        repositoryOf(null).saveName("Sam")

        assertEquals(before, names.byUserId.value)
        assertEquals("", repositoryOf(null).profile().first().name)
    }

    @Test
    fun extra_newAccount_hasItsOwnName() = runTest {
        names.store("new", "Sam")

        repositoryOf("new").saveName("Sammy")

        assertEquals("Sammy", repositoryOf("new").profile().first().name)
        assertEquals("Alex Rivera", repositoryOf(SAMPLE_USER_ID).profile().first().name)
    }
}

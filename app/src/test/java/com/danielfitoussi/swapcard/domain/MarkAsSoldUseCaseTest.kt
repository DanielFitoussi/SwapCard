package com.danielfitoussi.swapcard.domain

import com.danielfitoussi.swapcard.testing.FakeListingRepository
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.fullListing
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MarkAsSoldUseCaseTest {

    private val repository = FakeListingRepository()
    private val markAsSold = MarkAsSoldUseCase(repository, FakeSessionRepository())

    private suspend fun assertRefused(expected: MarkAsSoldResult, full: FullListing?) {
        repository.one.value = Result.success(full)

        assertEquals(expected, markAsSold("1"))
        assertEquals(emptyList<String>(), repository.markedSold)
    }

    @Test
    fun extra_missingListing_isNotFound() = runTest {
        assertRefused(MarkAsSoldResult.NotFound, null)
    }

    @Test
    fun s1_4_otherUser_isNotOwner() = runTest {
        assertRefused(MarkAsSoldResult.NotOwner, fullListing(sellerId = "other"))
    }

    // The owner is checked before the sold mark.
    @Test
    fun extra_otherUsersSoldListing_isNotOwner() = runTest {
        assertRefused(MarkAsSoldResult.NotOwner, fullListing(sellerId = "other", sold = true))
    }

    @Test
    fun extra_alreadySold_isAlreadySold() = runTest {
        assertRefused(MarkAsSoldResult.AlreadySold, fullListing(sold = true))
    }

    @Test
    fun s1_1_owner_marks() = runTest {
        repository.one.value = Result.success(fullListing())

        assertEquals(MarkAsSoldResult.Sold, markAsSold("1"))
        assertEquals(listOf("1"), repository.markedSold)
    }
}

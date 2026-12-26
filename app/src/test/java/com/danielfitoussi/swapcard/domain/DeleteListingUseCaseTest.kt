package com.danielfitoussi.swapcard.domain

import com.danielfitoussi.swapcard.testing.FakeListingRepository
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.fullListing
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteListingUseCaseTest {

    private val repository = FakeListingRepository()
    private val deleteListing = DeleteListingUseCase(repository, FakeSessionRepository())

    @Test
    fun extra_missingListing_isNotFound() = runTest {
        repository.one.value = Result.success(null)

        assertEquals(DeleteListingResult.NotFound, deleteListing("1"))
        assertEquals(emptyList<String>(), repository.deleted)
    }

    @Test
    fun c7_3_otherUser_isNotOwner() = runTest {
        repository.one.value = Result.success(fullListing(sellerId = "other"))

        assertEquals(DeleteListingResult.NotOwner, deleteListing("1"))
        assertEquals(emptyList<String>(), repository.deleted)
    }

    @Test
    fun c7_1_owner_deletes() = runTest {
        repository.one.value = Result.success(fullListing())

        assertEquals(DeleteListingResult.Deleted, deleteListing("1"))
        assertEquals(listOf("1"), repository.deleted)
    }
}

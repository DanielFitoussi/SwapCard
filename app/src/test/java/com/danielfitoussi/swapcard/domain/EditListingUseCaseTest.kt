package com.danielfitoussi.swapcard.domain

import com.danielfitoussi.swapcard.testing.FakeListingRepository
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.fullListing
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class EditListingUseCaseTest {

    private val repository = FakeListingRepository()
    private val editListing = EditListingUseCase(repository, FakeSessionRepository())
    private val fields = ListingFields(CardCondition.Damaged, "9.50", " Edited. ", " Discord new ", false)
    private val blank = fields.copy(description = " ")

    private suspend fun assertRefused(expected: EditListingResult, full: FullListing?, input: ListingFields = fields) {
        repository.one.value = Result.success(full)

        assertEquals(expected, editListing("1", input))
        assertEquals(emptyList<ListingChanges>(), repository.updated)
    }

    @Test
    fun c6_1_validEdit_isSaved() = runTest {
        repository.one.value = Result.success(fullListing())

        assertEquals(EditListingResult.Saved, editListing("7", fields))
        val changes = ListingChanges(CardCondition.Damaged, 950, "Edited.", "Discord new", false)
        assertEquals(listOf(changes), repository.updated)
        assertEquals(listOf("7"), repository.updatedIds)
    }

    @Test
    fun c6_3_blankField_isIncomplete() = runTest {
        assertRefused(EditListingResult.Incomplete, fullListing(), blank)
    }

    @Test
    fun extra_missingListing_isNotFound() = runTest {
        assertRefused(EditListingResult.NotFound, null)
    }

    @Test
    fun c6_4_otherUser_isNotOwner() = runTest {
        assertRefused(EditListingResult.NotOwner, fullListing(sellerId = "other"))
    }

    @Test
    fun extra_soldListing_isRefused() = runTest {
        assertRefused(EditListingResult.Sold, fullListing(sold = true))
    }

    @Test
    fun extra_checkOrder_soldBeforeFields() = runTest {
        val empty = ListingFields(null, "", "", "", false)

        assertRefused(EditListingResult.Sold, fullListing(sold = true), empty)
    }

    @Test
    fun extra_checkOrder_ownerBeforeFields() = runTest {
        assertRefused(EditListingResult.NotOwner, fullListing(sellerId = "other", sold = true), blank)
    }
}

package com.danielfitoussi.swapcard.domain

import com.danielfitoussi.swapcard.testing.FakeListingRepository
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.fullListing
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ViewListingUseCaseTest {

    private val repository = FakeListingRepository()
    private val viewListing = ViewListingUseCase(repository, FakeSessionRepository())

    private suspend fun view(full: FullListing?): ViewListingResult {
        repository.one.value = Result.success(full)
        return viewListing("1").first()
    }

    @Test
    fun m7_2_missingListing_isUnavailable() = runTest {
        assertEquals(ViewListingResult.Unavailable, view(null))
    }

    @Test
    fun s1_2_soldListing_isUnavailableToOthers() = runTest {
        assertEquals(ViewListingResult.Unavailable, view(fullListing(sellerId = "other", sold = true)))
    }

    @Test
    fun c6_4_otherUser_hasNoActions() = runTest {
        val full = fullListing(sellerId = "other")

        assertEquals(ViewListingResult.Shown(full, emptySet()), view(full))
    }

    @Test
    fun extra_ownActiveListing_allowsAllThree() = runTest {
        val full = fullListing()
        val all = setOf(ListingAction.Edit, ListingAction.MarkAsSold, ListingAction.Delete)

        assertEquals(ViewListingResult.Shown(full, all), view(full))
    }

    @Test
    fun s1_1_ownSoldListing_allowsDeleteOnly() = runTest {
        val full = fullListing(sold = true)

        assertEquals(ViewListingResult.Shown(full, setOf(ListingAction.Delete)), view(full))
    }
}

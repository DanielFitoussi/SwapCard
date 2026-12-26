package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.ListingChanges
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryListingRepositoryTest {

    private val repository = InMemoryListingRepository()

    // Another seller's listing: the user's own are never in the Feed.
    private val id = "sample-charizard"

    private suspend fun isInTheFeed() = repository.listings().first().any { it.id == id }

    @Test
    fun c6_1_update_reachesDetailsAndBothLists() = runTest {
        val mine = "sample-my-blastoise"
        val changes = ListingChanges(CardCondition.Damaged, 900, "Edited.", "Discord new", openToTrade = true)

        repository.update(mine, changes)
        repository.update(id, changes)

        val details = repository.listing(mine).first()
        assertEquals("Edited.", details?.description)
        assertEquals("Discord new", details?.contactDetails)
        val own = repository.myListings().first().first { it.id == mine }
        assertEquals(CardCondition.Damaged, own.condition)
        assertTrue(own.openToTrade)
        assertEquals(900L, repository.listings().first().first { it.id == id }.priceCents)
    }

    @Test
    fun s1_2_soldListing_leavesTheFeed() = runTest {
        assertTrue(isInTheFeed())

        repository.markAsSold(id)

        assertFalse(isInTheFeed())
    }
}

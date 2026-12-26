package com.danielfitoussi.swapcard.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryListingRepositoryTest {

    private val repository = InMemoryListingRepository()

    // Another seller's listing: the user's own are never in the Feed.
    private val id = "sample-charizard"

    private suspend fun isInTheFeed() = repository.listings().first().any { it.id == id }

    @Test
    fun s1_2_soldListing_leavesTheFeed() = runTest {
        assertTrue(isInTheFeed())

        repository.markAsSold(id)

        assertFalse(isInTheFeed())
    }
}

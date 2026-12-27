package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.ListingChanges
import com.danielfitoussi.swapcard.domain.NewListing
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class InMemoryListingRepositoryTest {

    private val repository = repositoryOf(SAMPLE_USER_ID)

    private fun repositoryOf(userId: String?) = InMemoryListingRepository(FakeSessionRepository(signedInAs = userId))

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

    private val newListing = NewListing(
        card = ChosenCard(Card("base1-58", "Pikachu", "Base Set"), CardVersion.Reverse),
        changes = ListingChanges(CardCondition.Damaged, 2_200, "New.", "Discord me", openToTrade = true),
        sellerId = SAMPLE_USER_ID,
        sellerName = "Alex Rivera"
    )

    @Test
    fun m4_1_publish_isFirstInMyListings() = runTest {
        val before = Instant.now()

        repository.publish(newListing)
        repository.publish(newListing)

        val mine = repository.myListings().first()
        assertNotEquals(mine[0].id, mine[1].id)
        assertEquals(mine[1].copy(id = mine[0].id, createdAt = mine[0].createdAt), mine[0])
        assertFalse(mine[1].createdAt.isBefore(before))
        assertFalse(mine[0].createdAt.isBefore(mine[1].createdAt))
        val first = repository.listing(mine[0].id).first()
        assertEquals("Pikachu", first?.listing?.cardName)
        assertEquals("Base Set", first?.listing?.setName)
        assertEquals(CardVersion.Reverse, first?.listing?.version)
        assertEquals(2_200L, first?.listing?.priceCents)
        assertEquals(CardCondition.Damaged, first?.listing?.condition)
        assertEquals(true, first?.listing?.openToTrade)
        assertEquals("New.", first?.description)
        assertEquals("Discord me", first?.contactDetails)
        assertEquals(SAMPLE_USER_ID, first?.sellerId)
        assertEquals("Alex Rivera", first?.sellerName)
    }

    @Test
    fun extra_publishedShown_clearsFlag() = runTest {
        assertFalse(repository.justPublished.value)

        repository.publish(newListing)
        assertTrue(repository.justPublished.value)

        repository.publishedShown()
        assertFalse(repository.justPublished.value)
    }

    @Test
    fun c5_2_newAccount_hasNoOwnListings() = runTest {
        val newAccount = repositoryOf("new")

        assertTrue(newAccount.myListings().first().isEmpty())
        val sellers = newAccount.listings().first().map { newAccount.listing(it.id).first()?.sellerId }
        assertTrue(SAMPLE_USER_ID in sellers)
    }

    @Test
    fun m1_1_signedOut_hasNoListings() = runTest {
        val signedOut = repositoryOf(null)

        assertTrue(signedOut.listings().first().isEmpty())
        assertTrue(signedOut.myListings().first().isEmpty())
    }

    @Test
    fun s1_2_soldListing_leavesTheFeed() = runTest {
        assertTrue(isInTheFeed())

        repository.markAsSold(id)

        assertFalse(isInTheFeed())
    }
}

package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.ListingChanges
import com.danielfitoussi.swapcard.domain.NewListing
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.drop
import com.danielfitoussi.swapcard.testing.failsWithIOException
import com.danielfitoussi.swapcard.testing.refuseChangesTo
import com.danielfitoussi.swapcard.testing.testDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.time.Duration.Companion.seconds

// On real SQLite, starting from the sample listings.
@RunWith(RobolectricTestRunner::class)
class ListingRepositoryImplTest {

    private var database = testDatabase()
    private val repository get() = repositoryOf(SAMPLE_USER_ID)

    private val mine = "sample-my-blastoise"
    private val others = "sample-charizard"

    private val changes = ListingChanges(CardCondition.Damaged, 900, "Edited.", "Discord new", openToTrade = true)
    private val newListing = NewListing(
        card = ChosenCard(Card("base1-58", "Pikachu", "Base Set", "https://example.com/58"), CardVersion.Reverse),
        changes = ListingChanges(CardCondition.Damaged, 2_200, "New.", "Discord me", openToTrade = true),
        sellerId = SAMPLE_USER_ID,
        sellerName = "Alex Rivera"
    )

    private fun repositoryOf(userId: String?) =
        ListingRepositoryImpl(database.listingDao(), FakeSessionRepository(signedInAs = userId))

    // What a restart of the app does to the database.
    private fun reopen() {
        database.close()
        database = testDatabase()
    }

    private suspend fun feedIds() = repository.listings().first().map { it.id }

    private suspend fun myIds() = repository.myListings().first().map { it.id }

    @After
    fun close() = database.close()

    @Test
    fun t5_2_reopenedDatabase_keepsListings() = runTest {
        repository.publish(newListing)
        val feed = repository.listings().first()
        val own = repository.myListings().first()

        reopen()

        assertEquals(3, feed.size)
        assertEquals(3, own.size)
        assertEquals(feed, repository.listings().first())
        assertEquals(own, repository.myListings().first())
    }

    @Test
    fun t5_2_deletedSample_staysDeletedAfterReopen() = runTest {
        repository.delete(mine)

        reopen()

        assertEquals(listOf("sample-my-snorlax"), myIds())
    }

    @Test
    fun m4_1_publish_isFirstInMyListings() = runTest {
        val before = Instant.now().truncatedTo(ChronoUnit.MILLIS)

        repository.publish(newListing)

        val first = repository.myListings().first().first()
        assertFalse(first.createdAt.isBefore(before))
        assertEquals("Pikachu", first.cardName)
        assertEquals("Base Set", first.setName)
        assertEquals(CardVersion.Reverse, first.version)
        assertEquals(CardCondition.Damaged, first.condition)
        assertEquals(2_200L, first.priceCents)
        assertTrue(first.openToTrade)
        assertFalse(first.sold)
        val details = repository.listing(first.id).first()
        assertEquals(first, details?.listing)
        assertEquals("New.", details?.description)
        assertEquals("Discord me", details?.contactDetails)
        assertEquals(SAMPLE_USER_ID, details?.sellerId)
        assertEquals("Alex Rivera", details?.sellerName)
        assertEquals("base1-58", database.listingDao().withSeller(first.id).first()?.listing?.cardId)
    }

    @Test
    fun m2_1_publish_savesCardImage() = runTest {
        repository.publish(newListing)

        val published = repository.myListings().first().first()
        assertEquals("https://example.com/58", published.cardImageUrl)
        assertEquals("https://example.com/58", repository.listing(published.id).first()?.listing?.cardImageUrl)
    }

    @Test
    fun m7_1_cardWithoutImage_isNull() = runTest {
        val card = Card("svp-085", "Pikachu with Grey Felt Hat", "SVP Black Star Promos", imageUrl = null)
        repository.publish(newListing.copy(card = ChosenCard(card, CardVersion.Normal)))

        val published = repository.myListings().first().first()
        assertEquals("Pikachu with Grey Felt Hat", published.cardName)
        assertNull(published.cardImageUrl)
    }

    @Test
    fun t5_3_reopenedDatabase_keepsImageAddress() = runTest {
        repository.publish(newListing)

        reopen()

        assertEquals("https://example.com/58", repository.myListings().first().first().cardImageUrl)
    }

    // SCR3 and SCR7: each sample has the image of its own card.
    @Test
    fun t5_3_feed_hasCardImages() = runTest {
        val expected = mapOf(
            "sample-charizard" to "https://assets.tcgdex.net/en/base/base1/4",
            "sample-pikachu" to "https://assets.tcgdex.net/en/base/base1/58",
            "sample-eevee" to "https://assets.tcgdex.net/en/base/base2/51"
        )

        assertEquals(expected, repository.listings().first().associate { it.id to it.cardImageUrl })
    }

    @Test
    fun t5_3_myListings_haveCardImages() = runTest {
        val expected = mapOf(
            "sample-my-blastoise" to "https://assets.tcgdex.net/en/base/base1/2",
            "sample-my-snorlax" to "https://assets.tcgdex.net/en/base/base2/27"
        )

        assertEquals(expected, repository.myListings().first().associate { it.id to it.cardImageUrl })
    }

    @Test
    fun extra_publishTwice_givesTwoListings() = runTest {
        repository.publish(newListing)
        repository.publish(newListing)

        assertEquals(4, myIds().toSet().size)
    }

    @Test
    fun m6_2_feed_isNewestFirst() = runTest {
        assertEquals(listOf("sample-charizard", "sample-pikachu", "sample-eevee"), feedIds())
    }

    @Test
    fun c5_1_myListings_areOnlyMine() = runTest {
        assertEquals(listOf("sample-my-blastoise", "sample-my-snorlax"), myIds())
    }

    @Test
    fun c5_2_newAccount_hasNoOwnListings() = runTest {
        val newAccount = repositoryOf("new")

        assertTrue(newAccount.myListings().first().isEmpty())
        assertTrue(newAccount.listings().first().any { it.id == mine })
    }

    @Test
    fun m1_1_signedOut_hasNoListings() = runTest {
        val signedOut = repositoryOf(null)

        assertTrue(signedOut.listings().first().isEmpty())
        assertTrue(signedOut.myListings().first().isEmpty())
    }

    // A list that ignores the log out never becomes empty, so the wait is short.
    @Test
    fun c4_2_logOut_emptiesTheShownLists() = runTest(timeout = 10.seconds) {
        val feedSession = FakeSessionRepository(signedInAs = SAMPLE_USER_ID)
        val feed = ListingRepositoryImpl(database.listingDao(), feedSession).listings()
        val mySession = FakeSessionRepository(signedInAs = SAMPLE_USER_ID)
        val own = ListingRepositoryImpl(database.listingDao(), mySession).myListings()

        assertTrue(feed.onEach { if (it.isNotEmpty()) feedSession.logOut() }.first { it.isEmpty() }.isEmpty())
        assertTrue(own.onEach { if (it.isNotEmpty()) mySession.logOut() }.first { it.isEmpty() }.isEmpty())
    }

    @Test
    fun c6_1_update_reachesDetailsAndBothLists() = runTest {
        val untouched = repository.listing("sample-my-snorlax").first()

        repository.update(mine, changes)
        repository.update(others, changes)

        val details = repository.listing(mine).first()
        assertEquals("Edited.", details?.description)
        assertEquals("Discord new", details?.contactDetails)
        val own = repository.myListings().first().first { it.id == mine }
        assertEquals(CardCondition.Damaged, own.condition)
        assertEquals("Blastoise", own.cardName)
        assertTrue(own.openToTrade)
        assertEquals(900L, repository.listings().first().first { it.id == others }.priceCents)
        assertEquals(untouched, repository.listing("sample-my-snorlax").first())
    }

    @Test
    fun c7_1_delete_removesListing() = runTest {
        repository.delete(mine)

        assertEquals(listOf("sample-my-snorlax"), myIds())
        assertEquals(3, feedIds().size)
    }

    @Test
    fun m7_2_deletedListing_isNull() = runTest {
        assertNotNull(repository.listing(others).first())

        repository.delete(others)

        assertNull(repository.listing(others).first())
    }

    @Test
    fun s1_1_soldListing_staysInMyListings() = runTest {
        repository.markAsSold(mine)

        assertTrue(repository.myListings().first().first { it.id == mine }.sold)
        assertEquals(3, feedIds().size)
    }

    @Test
    fun s1_2_soldListing_leavesTheFeed() = runTest {
        assertTrue(others in feedIds())

        repository.markAsSold(others)

        assertEquals(listOf("sample-pikachu", "sample-eevee"), feedIds())
    }

    @Test
    fun extra_rename_showsOnOldListings() = runTest {
        database.profileDao().rename(SAMPLE_USER_ID, "Lex")

        assertEquals("Lex", repository.listing(mine).first()?.sellerName)
    }

    @Test
    fun extra_sellerWithoutProfile_hasEmptyName() = runTest {
        val stranger = repositoryOf("stranger")
        stranger.publish(newListing.copy(sellerId = "stranger"))

        val id = stranger.myListings().first().first().id

        assertEquals("", stranger.listing(id).first()?.sellerName)
    }

    @Test
    fun extra_publishedShown_clearsFlag() = runTest {
        val repository = repository
        assertFalse(repository.justPublished.value)

        repository.publish(newListing)
        assertTrue(repository.justPublished.value)

        repository.publishedShown()
        assertFalse(repository.justPublished.value)
    }

    @Test
    fun extra_failedWrite_isIOExceptionAndChangesNothing() = runTest {
        val repository = repository
        val before = repository.myListings().first()
        database.refuseChangesTo("listings")

        assertTrue(failsWithIOException { repository.publish(newListing) })
        assertTrue(failsWithIOException { repository.update(mine, changes) })
        assertTrue(failsWithIOException { repository.markAsSold(mine) })
        assertTrue(failsWithIOException { repository.delete(mine) })

        assertFalse(repository.justPublished.value)
        assertEquals(before, repository.myListings().first())
    }

    @Test
    fun extra_failedRead_isIOException() = runTest {
        repository.listings().first()
        database.drop("listings")

        assertTrue(failsWithIOException { repository.listings().first() })
        assertTrue(failsWithIOException { repository.myListings().first() })
        assertTrue(failsWithIOException { repository.listing(mine).first() })
    }
}

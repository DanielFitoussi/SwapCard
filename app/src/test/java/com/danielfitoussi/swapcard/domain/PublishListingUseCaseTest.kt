package com.danielfitoussi.swapcard.domain

import com.danielfitoussi.swapcard.testing.FAKE_USER_ID
import com.danielfitoussi.swapcard.testing.FakeCardRepository
import com.danielfitoussi.swapcard.testing.FakeListingRepository
import com.danielfitoussi.swapcard.testing.FakeProfileRepository
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.PIKACHU
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PublishListingUseCaseTest {

    private val listings = FakeListingRepository()
    private val cards = FakeCardRepository()
    private val profiles = FakeProfileRepository().apply { emit("Alex Rivera") }
    private val publish = PublishListingUseCase(listings, cards, FakeSessionRepository(), profiles)

    // A version the fake card source lists.
    private val card = ChosenCard(PIKACHU, CardVersion.Reverse)
    private val fields = ListingFields(CardCondition.NearMint, "12.50", " Fine. ", "Discord a", false)

    @Test
    fun m4_1_validListing_isPublished() = runTest {
        assertEquals(PublishListingResult.Published, publish(card, fields))

        val changes = ListingChanges(CardCondition.NearMint, 1_250, "Fine.", "Discord a", false)
        assertEquals(listOf(NewListing(card, changes, FAKE_USER_ID, "Alex Rivera")), listings.published)
        assertEquals(listOf(PIKACHU.id), cards.askedVariants)
    }

    @Test
    fun s2_1_openToTrade_isPublished() = runTest {
        publish(card, fields.copy(openToTrade = true))

        assertEquals(true, listings.published.single().changes.openToTrade)
    }

    @Test
    fun m3_2_noCard_isRefused() = runTest {
        assertEquals(PublishListingResult.NoCardOrVersion, publish(null, fields))

        assertNothingPublished()
    }

    @Test
    fun m3_2_versionNotListed_isRefused() = runTest {
        val holo = card.copy(version = CardVersion.Holo)

        assertEquals(PublishListingResult.NoCardOrVersion, publish(holo, fields))

        assertNothingPublished()
    }

    @Test
    fun m4_3_blankField_isIncomplete() = runTest {
        assertEquals(PublishListingResult.Incomplete, publish(card, fields.copy(contactDetails = " ")))

        assertNothingPublished()
    }

    @Test
    fun m4_4_zeroPrice_isInvalid() = runTest {
        assertEquals(PublishListingResult.InvalidPrice, publish(card, fields.copy(price = "0")))

        assertNothingPublished()
    }

    @Test
    fun extra_checkOrder_cardBeforeFields() = runTest {
        assertEquals(PublishListingResult.NoCardOrVersion, publish(null, fields.copy(price = "")))
    }

    @Test
    fun extra_signedOut_publishesNothing() = runTest {
        val signedOut = PublishListingUseCase(listings, cards, FakeSessionRepository(signedInAs = null), profiles)

        assertEquals(PublishListingResult.SignedOut, signedOut(card, fields))

        assertNothingPublished()
    }

    @Test
    fun m5_1_unreachable_publishesNothing() = runTest {
        cards.failure = CardSourceUnreachableException()

        assertEquals(cards.failure, failureOfPublish())

        assertNothingPublished()
    }

    @Test
    fun m4_5_offline_publishesNothing() = runTest {
        cards.failure = IOException("fake failure")

        assertEquals(cards.failure, failureOfPublish())

        assertNothingPublished()
    }

    @Test
    fun extra_badField_neverAsksTheCardSource() = runTest {
        cards.failure = CardSourceUnreachableException()

        assertEquals(PublishListingResult.Incomplete, publish(card, fields.copy(contactDetails = " ")))

        assertEquals(emptyList<String>(), cards.askedVariants)
    }

    @Test
    fun m4_5_saveFails_isNotPublished() = runTest {
        listings.actionsFail = true

        assertTrue(failureOfPublish() is IOException)

        assertFalse(listings.justPublished.value)
    }

    private suspend fun failureOfPublish() = runCatching { publish(card, fields) }.exceptionOrNull()

    private fun assertNothingPublished() = assertEquals(emptyList<NewListing>(), listings.published)
}

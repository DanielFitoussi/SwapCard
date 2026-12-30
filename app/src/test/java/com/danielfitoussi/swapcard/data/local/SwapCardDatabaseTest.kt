package com.danielfitoussi.swapcard.data.local

import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SwapCardDatabaseTest {

    private val database = swapCardDatabase(RuntimeEnvironment.getApplication())

    @After
    fun close() = database.close()

    // Every value differs from its column's neighbours, so a swapped column shows.
    private val listing = ListingEntity(
        id = "listing-1",
        sellerId = "seller-1",
        cardId = "base1-58",
        cardName = "Pikachu",
        setName = "Base Set",
        cardImageUrl = "https://example.com/card",
        version = CardVersion.Reverse,
        photoUrl = "https://example.com/photo",
        condition = CardCondition.Damaged,
        priceCents = 2_200,
        description = "A crease.",
        contactDetails = "Discord dana",
        openToTrade = true,
        sold = false,
        createdAt = 1_798_000_000_123
    )

    @Test
    fun extra_everyColumn_isStored() = runTest {
        database.profileDao().insert(ProfileEntity("seller-1", "Dana", "https://example.com/dana"))
        database.listingDao().insert(listing)

        assertEquals(ListingWithSeller(listing, "Dana"), database.listingDao().withSeller("listing-1").first())
        assertEquals(
            ProfileEntity("seller-1", "Dana", "https://example.com/dana"),
            database.profileDao().profile("seller-1").first()
        )
    }
}

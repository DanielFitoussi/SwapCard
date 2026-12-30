package com.danielfitoussi.swapcard.testing

import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.FullListing
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingChanges
import com.danielfitoussi.swapcard.domain.ListingRepository
import com.danielfitoussi.swapcard.domain.NewListing
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.Instant

// Answers nothing until a test calls emit or fail, emitMine or failMine, or sets one.
class FakeListingRepository : ListingRepository {
    private val result = MutableStateFlow<Result<List<Listing>>?>(null)
    private val mine = MutableStateFlow<Result<List<Listing>>?>(null)

    // What listing(id) answers; a success of null is a listing that is gone.
    val one = MutableStateFlow<Result<FullListing?>?>(null)

    // delete, markAsSold and update: what was asked for, whether it fails, and what it waits for.
    val deleted = mutableListOf<String>()
    val markedSold = mutableListOf<String>()
    val updated = mutableListOf<ListingChanges>()
    val updatedIds = mutableListOf<String>()

    // What publish was given, and the flag it raises.
    val published = mutableListOf<NewListing>()
    override val justPublished = MutableStateFlow(false)

    // The ids listing(id) was asked for.
    val loadedIds = mutableListOf<String>()
    var actionsFail = false
    var actionGate: CompletableDeferred<Unit>? = null

    override fun listings(): Flow<List<Listing>> = result.answers()

    override fun myListings(): Flow<List<Listing>> = mine.answers()

    override fun listing(id: String): Flow<FullListing?> {
        loadedIds += id
        return one.answers()
    }

    override suspend fun delete(id: String) {
        deleted += id
        finishAction(actionGate, actionsFail)
        one.value = Result.success(null)
    }

    override suspend fun markAsSold(id: String) {
        markedSold += id
        finishAction(actionGate, actionsFail)
        val full = one.value?.getOrNull() ?: return
        one.value = Result.success(full.copy(listing = full.listing.copy(sold = true)))
    }

    override suspend fun update(id: String, changes: ListingChanges) {
        updated += changes
        updatedIds += id
        finishAction(actionGate, actionsFail)
        val full = one.value?.getOrNull() ?: return
        one.value = Result.success(
            full.copy(
                listing = full.listing.copy(
                    condition = changes.condition,
                    priceCents = changes.priceCents,
                    openToTrade = changes.openToTrade
                ),
                description = changes.description,
                contactDetails = changes.contactDetails
            )
        )
    }

    override suspend fun publish(listing: NewListing) {
        published += listing
        finishAction(actionGate, actionsFail)
        justPublished.value = true
    }

    override fun publishedShown() {
        justPublished.value = false
    }

    fun emit(listings: List<Listing>) {
        result.value = Result.success(listings)
    }

    fun fail() {
        result.value = Result.failure(IOException("fake failure"))
    }

    // The Feed and My listings both wait again.
    fun stopAnswering() {
        result.value = null
        mine.value = null
    }

    fun emitMine(listings: List<Listing>) {
        mine.value = Result.success(listings)
    }

    fun failMine() {
        mine.value = Result.failure(IOException("fake failure"))
    }
}

private fun <T> MutableStateFlow<Result<T>?>.answers(): Flow<T> = filterNotNull().map { it.getOrThrow() }

private suspend fun finishAction(gate: CompletableDeferred<Unit>?, fails: Boolean) {
    gate?.await()
    if (fails) throw IOException("fake failure")
}

// A listing of the user FakeSessionRepository answers, unless another seller is given.
fun fullListing(sellerId: String = FAKE_USER_ID, sold: Boolean = false) = FullListing(
    listing = Listing(
        id = "1",
        cardName = "Charizard",
        setName = "Base Set",
        cardImageUrl = "https://example.com/4",
        version = CardVersion.Holo,
        condition = CardCondition.NearMint,
        priceCents = 12_000,
        openToTrade = true,
        createdAt = Instant.EPOCH,
        sold = sold
    ),
    sellerId = sellerId,
    sellerName = "Alex Rivera",
    description = "Light edge wear, no creases.",
    contactDetails = "Discord alexr"
)

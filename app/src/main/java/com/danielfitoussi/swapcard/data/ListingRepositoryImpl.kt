package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.data.local.ListingDao
import com.danielfitoussi.swapcard.data.local.ListingEdit
import com.danielfitoussi.swapcard.data.local.ListingEntity
import com.danielfitoussi.swapcard.data.local.savingToDatabase
import com.danielfitoussi.swapcard.data.local.toFullListing
import com.danielfitoussi.swapcard.data.local.toListing
import com.danielfitoussi.swapcard.data.local.withDatabaseFailures
import com.danielfitoussi.swapcard.domain.FullListing
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingChanges
import com.danielfitoussi.swapcard.domain.ListingRepository
import com.danielfitoussi.swapcard.domain.NewListing
import com.danielfitoussi.swapcard.domain.SessionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.util.UUID

// Listings in Room only. Firestore and the bookmarks arrive in stage 5.
class ListingRepositoryImpl(
    private val dao: ListingDao,
    private val session: SessionRepository
) : ListingRepository {
    private val published = MutableStateFlow(false)

    override val justPublished: StateFlow<Boolean> = published.asStateFlow()

    override fun listings(): Flow<List<Listing>> = listingsFor(dao::unsoldOfOthers)

    override fun myListings(): Flow<List<Listing>> = listingsFor(dao::ofSeller)

    override fun listing(id: String): Flow<FullListing?> =
        dao.withSeller(id).map { it?.toFullListing() }.withDatabaseFailures()

    override suspend fun delete(id: String) = savingToDatabase { dao.delete(id) }

    override suspend fun markAsSold(id: String) = savingToDatabase { dao.markAsSold(id) }

    override suspend fun update(id: String, changes: ListingChanges) = savingToDatabase {
        dao.update(
            ListingEdit(
                id = id,
                condition = changes.condition,
                priceCents = changes.priceCents,
                description = changes.description,
                contactDetails = changes.contactDetails,
                openToTrade = changes.openToTrade
            )
        )
    }

    override suspend fun publish(listing: NewListing) {
        savingToDatabase { dao.insert(listing.toEntity()) }
        published.value = true
    }

    override fun publishedShown() {
        published.value = false
    }

    // Nobody signed in sees no listing (M1).
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun listingsFor(query: (String) -> Flow<List<ListingEntity>>): Flow<List<Listing>> =
        session.userId
            .flatMapLatest { userId -> if (userId == null) flowOf(emptyList()) else query(userId) }
            .map { rows -> rows.map(ListingEntity::toListing) }
            .withDatabaseFailures()

    // The seller's name is not copied: it is read from profiles, so a rename shows on old listings.
    // The pictures' addresses come with images (step 4.4) and photos (stages 5.3 and 5.6).
    private fun NewListing.toEntity() = ListingEntity(
        id = UUID.randomUUID().toString(),
        sellerId = sellerId,
        cardId = card.card.id,
        cardName = card.card.name,
        setName = card.card.setName,
        cardImageUrl = null,
        version = card.version,
        photoUrl = null,
        condition = changes.condition,
        priceCents = changes.priceCents,
        description = changes.description,
        contactDetails = changes.contactDetails,
        openToTrade = changes.openToTrade,
        sold = false,
        createdAt = Instant.now().toEpochMilli()
    )
}

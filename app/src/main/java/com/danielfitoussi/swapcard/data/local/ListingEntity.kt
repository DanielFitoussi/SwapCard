package com.danielfitoussi.swapcard.data.local

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.FullListing
import com.danielfitoussi.swapcard.domain.Listing
import java.time.Instant

// The table in SPEC.md, "Room table listings". Enums are stored by name, so renaming a value needs a migration.
@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey val id: String,
    val sellerId: String,
    val cardId: String,
    val cardName: String,
    val setName: String,
    val cardImageUrl: String?,
    val version: CardVersion,
    val photoUrl: String?,
    val condition: CardCondition,
    val priceCents: Long,
    val description: String,
    val contactDetails: String,
    val openToTrade: Boolean,
    val sold: Boolean,
    // Milliseconds since 1970, UTC.
    val createdAt: Long
)

// The columns an edit changes, and the id of the row it changes.
data class ListingEdit(
    val id: String,
    val condition: CardCondition,
    val priceCents: Long,
    val description: String,
    val contactDetails: String,
    val openToTrade: Boolean
)

// A listing with its seller's name from profiles, or null when that profile is not saved.
data class ListingWithSeller(
    @Embedded val listing: ListingEntity,
    val sellerName: String?
)

fun ListingEntity.toListing() = Listing(
    id = id,
    cardName = cardName,
    setName = setName,
    cardImageUrl = cardImageUrl,
    version = version,
    condition = condition,
    priceCents = priceCents,
    openToTrade = openToTrade,
    createdAt = Instant.ofEpochMilli(createdAt),
    sold = sold
)

fun ListingWithSeller.toFullListing() = FullListing(
    listing = listing.toListing(),
    sellerId = listing.sellerId,
    sellerName = sellerName.orEmpty(),
    description = listing.description,
    contactDetails = listing.contactDetails
)

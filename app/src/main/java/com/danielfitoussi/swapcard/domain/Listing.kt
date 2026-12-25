package com.danielfitoussi.swapcard.domain

import java.time.Instant

data class Listing(
    val id: String,
    val cardName: String,
    val setName: String,
    val version: CardVersion,
    val condition: CardCondition,
    val priceCents: Long,
    val openToTrade: Boolean,
    val createdAt: Instant,
    val sold: Boolean = false
)

enum class CardVersion { Normal, Holo, Reverse }

enum class CardCondition { NearMint, LightlyPlayed, ModeratelyPlayed, HeavilyPlayed, Damaged }

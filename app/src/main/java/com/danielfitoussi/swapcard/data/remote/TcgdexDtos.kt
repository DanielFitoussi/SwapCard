package com.danielfitoussi.swapcard.data.remote

import kotlinx.serialization.Serializable

// What TCGdex answers, only the fields the app reads. They stay in data/ (D4).

// A card in a search answer. It names no set: the set id is the card id without "-" and localId.
// Some cards have no image, and then the field is not there.
@Serializable
data class CardBriefDto(val id: String, val localId: String, val name: String, val image: String? = null)

@Serializable
data class CardDto(
    val id: String,
    val name: String,
    val set: SetDto,
    val image: String? = null,
    val variants: VariantsDto = VariantsDto()
)

@Serializable
data class SetDto(val id: String, val name: String)

@Serializable
data class VariantsDto(val normal: Boolean = false, val holo: Boolean = false, val reverse: Boolean = false)

@Serializable
data class SeriesDto(val sets: List<SetDto>)

package com.danielfitoussi.swapcard.listingtext

import androidx.annotation.StringRes
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion

// The words for a listing's values, shared by the screens that show listings.

@get:StringRes
val CardVersion.label: Int
    get() = when (this) {
        CardVersion.Normal -> R.string.version_normal
        CardVersion.Holo -> R.string.version_holo
        CardVersion.Reverse -> R.string.version_reverse
    }

@get:StringRes
val CardCondition.label: Int
    get() = when (this) {
        CardCondition.NearMint -> R.string.condition_near_mint
        CardCondition.LightlyPlayed -> R.string.condition_lightly_played
        CardCondition.ModeratelyPlayed -> R.string.condition_moderately_played
        CardCondition.HeavilyPlayed -> R.string.condition_heavily_played
        CardCondition.Damaged -> R.string.condition_damaged
    }

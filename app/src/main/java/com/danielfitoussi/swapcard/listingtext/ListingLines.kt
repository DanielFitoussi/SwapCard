package com.danielfitoussi.swapcard.listingtext

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.formatUsd
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// The lines of text about a listing that more than one screen shows.

@Composable
fun SetAndVersionText(setName: String, version: CardVersion) {
    Text(
        text = stringResource(R.string.listing_set_and_version, setName, stringResource(version.label)),
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
fun ConditionAndPriceText(condition: CardCondition, priceCents: Long) {
    val price = remember(priceCents) { formatUsd(priceCents) }
    Text(
        text = stringResource(R.string.listing_condition_and_price, stringResource(condition.label), price),
        style = MaterialTheme.typography.bodyLarge
    )
}

// The whole card in one line, on the listing forms.
@Composable
fun CardLineText(cardName: String, setName: String, version: CardVersion) {
    Text(
        text = stringResource(R.string.listing_card_line, cardName, setName, stringResource(version.label)),
        style = MaterialTheme.typography.titleMedium
    )
}

@ThemePreviews
@Composable
private fun ListingLinesPreview() {
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)) {
            SetAndVersionText(setName = "Base Set", version = CardVersion.Holo)
            ConditionAndPriceText(condition = CardCondition.NearMint, priceCents = 12_000)
            CardLineText(cardName = "Charizard", setName = "Base Set", version = CardVersion.Holo)
        }
    }
}

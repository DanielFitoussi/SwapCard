package com.danielfitoussi.swapcard.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.listingtext.label
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.formatUsd
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing
import java.time.Instant

@Composable
fun ListingRow(listing: Listing, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tag = stringResource(R.string.listing_open_to_trade)
    Card(
        onClick = onClick,
        // The listing card colour of DESIGN.md.
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier
            .fillMaxWidth()
            .semantics { if (listing.openToTrade) stateDescription = tag }
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.l),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
        ) {
            ListingText(listing)
            if (listing.openToTrade) {
                // The card reads the tag, so the row stays one item for a screen reader.
                TradeTag(text = tag, onClick = onClick)
            }
        }
    }
}

@Composable
private fun TradeTag(text: String, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(text = text, style = MaterialTheme.typography.labelMedium) },
        modifier = Modifier.clearAndSetSemantics {},
        shape = MaterialTheme.shapes.small,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            labelColor = MaterialTheme.colorScheme.onTertiaryContainer
        ),
        border = null
    )
}

@Composable
private fun ListingText(listing: Listing) {
    val price = remember(listing.priceCents) { formatUsd(listing.priceCents) }
    Text(text = listing.cardName, style = MaterialTheme.typography.titleMedium)
    Text(
        text = stringResource(
            R.string.listing_set_and_version,
            listing.setName,
            stringResource(listing.version.label)
        ),
        style = MaterialTheme.typography.bodyMedium
    )
    Text(
        text = stringResource(R.string.listing_condition_and_price, stringResource(listing.condition.label), price),
        style = MaterialTheme.typography.bodyLarge
    )
}

internal val PreviewListing = Listing(
    id = "preview",
    cardName = "Charizard",
    setName = "Base Set",
    version = CardVersion.Holo,
    condition = CardCondition.NearMint,
    priceCents = 12_000,
    openToTrade = true,
    createdAt = Instant.EPOCH
)

@ThemePreviews
@Composable
private fun ListingRowPreview() {
    PreviewSurface { ListingRow(listing = PreviewListing, onClick = {}) }
}

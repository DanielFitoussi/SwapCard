package com.danielfitoussi.swapcard.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.listingtext.ConditionAndPriceText
import com.danielfitoussi.swapcard.listingtext.SetAndVersionText
import com.danielfitoussi.swapcard.ui.CardThumbnail
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.StatusTag
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing
import java.time.Instant

@Composable
fun ListingRow(listing: Listing, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // The card merges its texts, the tag included, so the row is one item for a screen reader.
    Card(
        onClick = onClick,
        // The listing card colour of DESIGN.md.
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.l),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardThumbnail(listing.cardImageUrl, cardName = listing.cardName)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
            ) {
                Text(text = listing.cardName, style = MaterialTheme.typography.titleMedium)
                SetAndVersionText(listing.setName, listing.version)
                ConditionAndPriceText(listing.condition, listing.priceCents)
                if (listing.openToTrade) {
                    StatusTag(text = stringResource(R.string.listing_open_to_trade), muted = false)
                }
            }
        }
    }
}

internal val PreviewListing = Listing(
    id = "preview",
    cardName = "Charizard",
    setName = "Base Set",
    cardImageUrl = null,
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

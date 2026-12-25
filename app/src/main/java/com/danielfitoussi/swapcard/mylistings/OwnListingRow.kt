package com.danielfitoussi.swapcard.mylistings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

// One of the user's own listings. The title opens it; only an unsold one can be edited.
@Composable
fun OwnListingRow(listing: Listing, onOpen: () -> Unit, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        // The default filled card has the Sold tag's colour, which would hide the tag (DESIGN.md).
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.l),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
        ) {
            Text(
                text = listing.cardName,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onOpen)
                    .minimumInteractiveComponentSize()
            )
            ListingValues(listing)
            StatusTag(sold = listing.sold)
            if (!listing.sold) {
                EditButton(cardName = listing.cardName, onClick = onEdit)
            }
        }
    }
}

@Composable
private fun ListingValues(listing: Listing) {
    val price = remember(listing.priceCents) { formatUsd(listing.priceCents) }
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

@Composable
private fun StatusTag(sold: Boolean) {
    val status = stringResource(if (sold) R.string.my_listings_sold else R.string.my_listings_active)
    val scheme = MaterialTheme.colorScheme
    // A tag, not an action: it is not clickable.
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (sold) scheme.surfaceContainerHighest else scheme.tertiaryContainer,
        contentColor = if (sold) scheme.onSurfaceVariant else scheme.onTertiaryContainer
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.s, vertical = MaterialTheme.spacing.xs)
        )
    }
}

@Composable
private fun EditButton(cardName: String, onClick: () -> Unit) {
    val description = stringResource(R.string.my_listings_edit_description, cardName)
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = description }
    ) {
        Text(text = stringResource(R.string.action_edit))
    }
}

internal val PreviewOwnListings = listOf(
    Listing(
        id = "preview-active",
        cardName = "Charizard",
        setName = "Base Set",
        version = CardVersion.Holo,
        condition = CardCondition.NearMint,
        priceCents = 12_000,
        openToTrade = false,
        createdAt = Instant.EPOCH
    ),
    Listing(
        id = "preview-sold",
        cardName = "Pikachu",
        setName = "Base Set",
        version = CardVersion.Normal,
        condition = CardCondition.LightlyPlayed,
        priceCents = 450,
        openToTrade = false,
        createdAt = Instant.EPOCH,
        sold = true
    )
)

@ThemePreviews
@Composable
private fun OwnListingRowPreview() {
    PreviewSurface { OwnListingRow(listing = PreviewOwnListings.first(), onOpen = {}, onEdit = {}) }
}

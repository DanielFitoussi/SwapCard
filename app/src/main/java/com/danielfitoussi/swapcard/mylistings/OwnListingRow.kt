package com.danielfitoussi.swapcard.mylistings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CardThumbnail(listing.cardImageUrl, cardName = listing.cardName)
                OwnListingTexts(listing, onOpen, modifier = Modifier.weight(1f))
            }
            if (!listing.sold) {
                EditButton(cardName = listing.cardName, onClick = onEdit)
            }
        }
    }
}

@Composable
private fun OwnListingTexts(listing: Listing, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)) {
        Text(
            text = listing.cardName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onOpen)
                .minimumInteractiveComponentSize()
        )
        SetAndVersionText(listing.setName, listing.version)
        ConditionAndPriceText(listing.condition, listing.priceCents)
        StatusTag(
            text = stringResource(if (listing.sold) R.string.listing_sold else R.string.my_listings_active),
            muted = listing.sold
        )
    }
}

@Composable
private fun EditButton(cardName: String, onClick: () -> Unit) {
    val description = stringResource(R.string.my_listings_edit_description, cardName)
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = description },
        // DESIGN.md gives outlined buttons outline; the Material default is outlineVariant.
        border = BorderStroke(ButtonDefaults.outlinedButtonBorder().width, MaterialTheme.colorScheme.outline)
    ) {
        Text(text = stringResource(R.string.action_edit))
    }
}

internal val PreviewOwnListings = listOf(
    Listing(
        id = "preview-active",
        cardName = "Charizard",
        setName = "Base Set",
        cardImageUrl = null,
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
        cardImageUrl = null,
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

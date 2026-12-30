package com.danielfitoussi.swapcard.listingdetails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.FullListing
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingAction
import com.danielfitoussi.swapcard.listingtext.SetAndVersionText
import com.danielfitoussi.swapcard.listingtext.label
import com.danielfitoussi.swapcard.ui.CARD_ASPECT_RATIO
import com.danielfitoussi.swapcard.ui.CardImage
import com.danielfitoussi.swapcard.ui.CardImageSize
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.StatusTag
import com.danielfitoussi.swapcard.ui.formatUsd
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing
import java.time.Instant

// DESIGN.md gives pictures a shape and a colour, but no size.
private val SellerPictureSize = 48.dp

// Everything here only shows, except the owner's buttons.
@Composable
internal fun ListingDetailsContent(
    state: ListingDetailsUiState.Content,
    onEvent: (ListingDetailsEvent) -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val full = state.listing
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)) {
            val name = full.listing.cardName
            CardImage(
                imageUrl = full.listing.cardImageUrl,
                size = CardImageSize.High,
                description = stringResource(R.string.listing_official_image, name),
                modifier = Modifier.weight(1f)
            )
            ImagePlaceholder(
                description = stringResource(R.string.listing_seller_photo, name),
                modifier = Modifier.weight(1f).aspectRatio(CARD_ASPECT_RATIO)
            )
        }
        CardAndPrice(full.listing)
        Text(text = full.description, style = MaterialTheme.typography.bodyMedium)
        Seller(full)
        OwnerButtons(state.allowedActions, onEvent, onEdit)
    }
}

// A placeholder until the seller's photo and picture are stored (stages 5.2, 5.3 and 5.6).
@Composable
private fun ImagePlaceholder(description: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.semantics {
            contentDescription = description
            role = Role.Image
        },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {}
}

@Composable
private fun CardAndPrice(listing: Listing) {
    val price = remember(listing.priceCents) { formatUsd(listing.priceCents) }
    DetailsCard {
        Text(text = listing.cardName, style = MaterialTheme.typography.titleMedium)
        SetAndVersionText(listing.setName, listing.version)
        if (listing.sold) {
            StatusTag(text = stringResource(R.string.listing_sold), muted = true)
        } else if (listing.openToTrade) {
            StatusTag(text = stringResource(R.string.listing_open_to_trade), muted = false)
        }
        Text(
            text = stringResource(R.string.listing_condition, stringResource(listing.condition.label)),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = stringResource(R.string.listing_asking_price, price),
            style = MaterialTheme.typography.bodyMedium
        )
        // Read as one item, so the price keeps its label.
        Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
            Text(text = stringResource(R.string.listing_market_label), style = MaterialTheme.typography.bodyMedium)
            // There is no card source yet, so there is no price to show.
            Text(
                text = stringResource(R.string.listing_market_unavailable),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// The picture and name sit directly above the contact details.
@Composable
private fun Seller(full: FullListing) {
    DetailsCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImagePlaceholder(
                description = stringResource(R.string.listing_seller_picture, full.sellerName),
                modifier = Modifier.size(SellerPictureSize)
            )
            Text(text = full.sellerName, style = MaterialTheme.typography.bodyMedium)
        }
        SelectionContainer {
            Text(
                text = stringResource(R.string.listing_contact, full.contactDetails),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun DetailsCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.m),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
        ) {
            content()
        }
    }
}

// Which buttons show is decided by ViewListingUseCase (A4).
@Composable
private fun OwnerButtons(actions: Set<ListingAction>, onEvent: (ListingDetailsEvent) -> Unit, onEdit: () -> Unit) {
    if (ListingAction.Edit in actions) {
        Button(onClick = dropUnlessResumed(block = onEdit), modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.action_edit))
        }
    }
    if (ListingAction.MarkAsSold in actions) {
        OutlinedButton(
            onClick = { onEvent(ListingDetailsEvent.AskMarkAsSold) },
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(ButtonDefaults.outlinedButtonBorder().width, MaterialTheme.colorScheme.outline)
        ) {
            Text(text = stringResource(R.string.action_mark_as_sold))
        }
    }
    if (ListingAction.Delete in actions) {
        TextButton(onClick = { onEvent(ListingDetailsEvent.AskDelete) }, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.action_delete))
        }
    }
}

private val PreviewFullListing = FullListing(
    listing = Listing(
        id = "preview",
        cardName = "Charizard",
        setName = "Base Set",
        cardImageUrl = null,
        version = CardVersion.Holo,
        condition = CardCondition.NearMint,
        priceCents = 12_000,
        openToTrade = true,
        createdAt = Instant.EPOCH
    ),
    sellerId = "preview-seller",
    sellerName = "Alex Rivera",
    description = "Light edge wear, no creases.",
    contactDetails = "Discord alexr"
)

internal val PreviewOwnContent = ListingDetailsUiState.Content(PreviewFullListing, ListingAction.entries.toSet())

@Composable
private fun ContentPreview(state: ListingDetailsUiState.Content) {
    PreviewSurface { ListingDetailsContent(state = state, onEvent = {}, onEdit = {}) }
}

@ThemePreviews
@Composable
private fun ListingDetailsBuyerPreview() {
    ContentPreview(PreviewOwnContent.copy(allowedActions = emptySet()))
}

@ThemePreviews
@Composable
private fun ListingDetailsOwnerPreview() {
    ContentPreview(PreviewOwnContent)
}

@ThemePreviews
@Composable
private fun ListingDetailsSoldOwnerPreview() {
    val sold = PreviewFullListing.copy(listing = PreviewFullListing.listing.copy(sold = true))
    ContentPreview(ListingDetailsUiState.Content(sold, setOf(ListingAction.Delete)))
}

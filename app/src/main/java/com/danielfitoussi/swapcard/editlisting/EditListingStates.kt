package com.danielfitoussi.swapcard.editlisting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingFields
import com.danielfitoussi.swapcard.listingform.ListingFieldActions
import com.danielfitoussi.swapcard.listingform.ListingFormFields
import com.danielfitoussi.swapcard.listingtext.label
import com.danielfitoussi.swapcard.ui.InlineError
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing
import java.time.Instant

@Composable
internal fun EditListingForm(
    form: EditListingUiState.Form,
    onEvent: (EditListingEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()
    // The message is at the top, and Save may be far below it.
    LaunchedEffect(form.errorId) {
        if (form.error != null) scroll.animateScrollTo(0)
    }
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(scroll)
            .padding(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
    ) {
        form.error?.let { InlineError(text = stringResource(it.message)) }
        FixedCard(form.listing)
        ListingFormFields(form.fields, fieldActions(onEvent))
        Button(onClick = { onEvent(EditListingEvent.Save) }, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.action_save))
        }
    }
}

private val EditError.message: Int
    get() = when (this) {
        EditError.Incomplete -> R.string.edit_incomplete
        EditError.InvalidPrice -> R.string.edit_invalid_price
        EditError.Offline -> R.string.edit_offline
        EditError.SaveFailed -> R.string.edit_save_failed
    }

// Plain text, not a disabled field, so it stays readable.
@Composable
private fun FixedCard(listing: Listing) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)) {
        Text(
            text = stringResource(
                R.string.edit_fixed_card,
                listing.cardName,
                listing.setName,
                stringResource(listing.version.label)
            ),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.edit_fixed_card_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun fieldActions(onEvent: (EditListingEvent) -> Unit) = ListingFieldActions(
    onCondition = { onEvent(EditListingEvent.ConditionChanged(it)) },
    onPrice = { onEvent(EditListingEvent.PriceChanged(it)) },
    onDescription = { onEvent(EditListingEvent.DescriptionChanged(it)) },
    onContact = { onEvent(EditListingEvent.ContactChanged(it)) },
    onOpenToTrade = { onEvent(EditListingEvent.OpenToTradeChanged(it)) }
)

private val PreviewForm = EditListingUiState.Form(
    listing = Listing(
        id = "preview",
        cardName = "Charizard",
        setName = "Base Set",
        version = CardVersion.Holo,
        condition = CardCondition.NearMint,
        priceCents = 12_000,
        openToTrade = true,
        createdAt = Instant.EPOCH
    ),
    fields = ListingFields(CardCondition.NearMint, "120.00", "Light edge wear, no creases.", "Discord alexr", true)
)

@ThemePreviews
@Composable
private fun EditListingContentPreview() {
    EditScreenPreview(PreviewForm)
}

@ThemePreviews
@Composable
private fun EditListingSavingPreview() {
    EditScreenPreview(PreviewForm.copy(isSaving = true))
}

@ThemePreviews
@Composable
private fun EditListingIncompletePreview() {
    EditScreenPreview(
        PreviewForm.copy(fields = PreviewForm.fields.copy(description = ""), error = EditError.Incomplete)
    )
}

@ThemePreviews
@Composable
private fun EditListingInvalidPricePreview() {
    EditScreenPreview(PreviewForm.copy(fields = PreviewForm.fields.copy(price = "0"), error = EditError.InvalidPrice))
}

@ThemePreviews
@Composable
private fun EditListingOfflinePreview() {
    EditScreenPreview(PreviewForm.copy(error = EditError.Offline))
}

@ThemePreviews
@Composable
private fun EditListingSaveFailedPreview() {
    EditScreenPreview(PreviewForm.copy(error = EditError.SaveFailed))
}

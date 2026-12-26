package com.danielfitoussi.swapcard.editlisting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingFields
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
        ConditionField(form.fields.condition, onEvent)
        TextFields(form.fields, onEvent)
        TradeSwitch(form.fields.openToTrade, onEvent)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConditionField(selected: CardCondition?, onEvent: (EditListingEvent) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected?.let { stringResource(it.label) }.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(text = stringResource(R.string.edit_condition_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
            CardCondition.entries.forEach { condition ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(condition.label)) },
                    onClick = {
                        expanded = false
                        onEvent(EditListingEvent.ConditionChanged(condition))
                    }
                )
            }
        }
    }
}

@Composable
private fun TextFields(fields: ListingFields, onEvent: (EditListingEvent) -> Unit) {
    OutlinedTextField(
        value = fields.price,
        onValueChange = { onEvent(EditListingEvent.PriceChanged(it)) },
        label = { Text(text = stringResource(R.string.edit_price_label)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = fields.description,
        onValueChange = { onEvent(EditListingEvent.DescriptionChanged(it)) },
        label = { Text(text = stringResource(R.string.edit_description_label)) },
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = fields.contactDetails,
        onValueChange = { onEvent(EditListingEvent.ContactChanged(it)) },
        label = { Text(text = stringResource(R.string.edit_contact_label)) },
        modifier = Modifier.fillMaxWidth()
    )
}

// The whole row is the switch, so the label is read with it.
@Composable
private fun TradeSwitch(isOn: Boolean, onEvent: (EditListingEvent) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = isOn,
                role = Role.Switch,
                onValueChange = { onEvent(EditListingEvent.OpenToTradeChanged(it)) }
            )
            .minimumInteractiveComponentSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
    ) {
        Text(
            text = stringResource(R.string.listing_open_to_trade),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = isOn,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        )
    }
}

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

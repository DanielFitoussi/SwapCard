package com.danielfitoussi.swapcard.listingform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.ListingField
import com.danielfitoussi.swapcard.domain.ListingFields
import com.danielfitoussi.swapcard.listingtext.label
import com.danielfitoussi.swapcard.ui.InlineError
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing
import kotlinx.coroutines.flow.collectLatest

// The fields a seller fills in, the same on Create listing and Edit listing.
@Composable
fun ListingFormFields(
    fields: ListingFields,
    actions: ListingFieldActions,
    modifier: Modifier = Modifier,
    notice: FieldNotice? = null
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)) {
        Noticed(ListingField.Condition, notice) { ConditionField(fields.condition, actions.onCondition, it) }
        TextFields(fields, actions, notice)
        TradeSwitch(fields.openToTrade, actions.onOpenToTrade)
    }
}

// Puts the field's message directly above it, brings both into view and gives the field focus.
@Composable
private fun Noticed(field: ListingField, notice: FieldNotice?, content: @Composable (Modifier) -> Unit) {
    val mine = notice?.takeIf { it.field == field }
    val focus = remember { FocusRequester() }
    val both = remember { BringIntoViewRequester() }
    val alone = remember { BringIntoViewRequester() }
    var hasFocus by remember { mutableStateOf(false) }
    if (mine != null) {
        // Asked for second, the field wins where the two cannot fit together.
        val bringIntoView: suspend () -> Unit = {
            withFrameNanos { }
            both.bringIntoView()
            alone.bringIntoView()
        }
        LaunchedEffect(mine.errorId) {
            if (!mine.isHandled) {
                withFrameNanos { }
                focus.requestFocus()
                // Before the scroll, which a newer one cancels.
                mine.onHandled()
                bringIntoView()
            }
        }
        // The keyboard opens after the focus moved and takes room, so both are brought into view again.
        // Only while it grows: closing it leaves the scroll where the user put it.
        val ime = WindowInsets.ime
        val density = LocalDensity.current
        LaunchedEffect(mine.errorId) {
            var previous = ime.getBottom(density)
            snapshotFlow { ime.getBottom(density) }.collectLatest { height ->
                val grew = height > previous
                previous = height
                if (grew && hasFocus) bringIntoView()
            }
        }
    }
    Column(
        modifier = Modifier.bringIntoViewRequester(both),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
    ) {
        if (mine != null) InlineError(text = mine.message)
        content(
            Modifier
                .bringIntoViewRequester(alone)
                .focusRequester(focus)
                .onFocusChanged { hasFocus = it.hasFocus }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConditionField(
    selected: CardCondition?,
    onSelect: (CardCondition) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected?.let { stringResource(it.label) }.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(text = stringResource(R.string.listing_condition_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = modifier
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
                        onSelect(condition)
                    }
                )
            }
        }
    }
}

@Composable
private fun TextFields(fields: ListingFields, actions: ListingFieldActions, notice: FieldNotice?) {
    Noticed(ListingField.Price, notice) {
        OutlinedTextField(
            value = fields.price,
            onValueChange = actions.onPrice,
            label = { Text(text = stringResource(R.string.listing_price_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = it.fillMaxWidth()
        )
    }
    Noticed(ListingField.Description, notice) {
        OutlinedTextField(
            value = fields.description,
            onValueChange = actions.onDescription,
            label = { Text(text = stringResource(R.string.listing_description_label)) },
            modifier = it.fillMaxWidth()
        )
    }
    Noticed(ListingField.Contact, notice) {
        OutlinedTextField(
            value = fields.contactDetails,
            onValueChange = actions.onContact,
            label = { Text(text = stringResource(R.string.listing_contact_label)) },
            modifier = it.fillMaxWidth()
        )
    }
}

// The whole row is the switch, so the label is read with it.
@Composable
private fun TradeSwitch(isOn: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = isOn, role = Role.Switch, onValueChange = onChange)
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

@ThemePreviews
@Composable
private fun ListingFormFieldsPreview() {
    PreviewSurface {
        ListingFormFields(
            fields = ListingFields(CardCondition.NearMint, "120.00", "Light edge wear.", "Discord alexr", true),
            actions = ListingFieldActions({}, {}, {}, {}, {})
        )
    }
}

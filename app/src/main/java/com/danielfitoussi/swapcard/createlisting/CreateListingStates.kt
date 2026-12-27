package com.danielfitoussi.swapcard.createlisting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.listingform.FieldNotice
import com.danielfitoussi.swapcard.listingform.ListingFieldActions
import com.danielfitoussi.swapcard.listingform.ListingFormFields
import com.danielfitoussi.swapcard.listingtext.label
import com.danielfitoussi.swapcard.ui.InlineError
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.Notice
import com.danielfitoussi.swapcard.ui.theme.spacing

// One column, so the card, the messages and the button scroll with the fields.
@Composable
internal fun CreateListingForm(
    form: CreateListingUiState.Form,
    onEvent: (CreateListingEvent) -> Unit,
    onChooseCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
    ) {
        CardSection(form, onEvent, onChooseCard)
        ListingFormFields(form.fields, fieldActions(onEvent), notice = fieldNotice(form, onEvent))
        PublishSection(form, onEvent)
    }
}

// The message about the card sits directly above the card's place.
@Composable
private fun CardSection(
    form: CreateListingUiState.Form,
    onEvent: (CreateListingEvent) -> Unit,
    onChooseCard: () -> Unit
) {
    Column(
        modifier = Modifier.broughtIntoView(form, onEvent, form.error == CreateListingError.NoCardOrVersion),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
    ) {
        if (form.error == CreateListingError.NoCardOrVersion) {
            InlineError(text = stringResource(R.string.create_no_card))
        }
        when (val card = form.card) {
            CardSlot.None -> ChooseCardButton(R.string.create_choose_card, onChooseCard)
            CardSlot.Restoring -> LoadingIndicator(
                text = stringResource(R.string.create_loading_card),
                modifier = Modifier.fillMaxWidth()
            )
            CardSlot.NotRestored -> {
                InlineError(text = stringResource(R.string.create_card_not_restored)) {
                    OutlinedButton(onClick = { onEvent(CreateListingEvent.RetryCard) }) {
                        Text(text = stringResource(R.string.action_retry))
                    }
                }
                ChooseCardButton(R.string.create_choose_card, onChooseCard)
            }
            is CardSlot.Chosen -> {
                ChosenCardText(card.card)
                ChooseCardButton(R.string.create_change_card, onChooseCard)
            }
        }
    }
}

@Composable
private fun ChooseCardButton(label: Int, onClick: () -> Unit) {
    // A second tap during the screen change is ignored.
    OutlinedButton(onClick = dropUnlessResumed(block = onClick), modifier = Modifier.fillMaxWidth()) {
        Text(text = stringResource(label))
    }
}

@Composable
private fun ChosenCardText(chosen: ChosenCard) {
    Text(
        text = stringResource(
            R.string.edit_fixed_card,
            chosen.card.name,
            chosen.card.setName,
            stringResource(chosen.version.label)
        ),
        style = MaterialTheme.typography.titleMedium
    )
}

// Offline and Unreachable sit directly above Publish.
@Composable
private fun PublishSection(form: CreateListingUiState.Form, onEvent: (CreateListingEvent) -> Unit) {
    val isSourceError = form.error == CreateListingError.Offline || form.error == CreateListingError.Unreachable
    Column(
        modifier = Modifier.broughtIntoView(form, onEvent, isSourceError),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
    ) {
        if (form.error == CreateListingError.Offline) {
            InlineError(text = stringResource(R.string.create_offline))
        }
        if (form.error == CreateListingError.Unreachable) {
            InlineError(text = stringResource(R.string.create_unreachable)) {
                OutlinedButton(onClick = { onEvent(CreateListingEvent.Publish) }) {
                    Text(text = stringResource(R.string.action_retry))
                }
            }
        }
        Button(
            onClick = { onEvent(CreateListingEvent.Publish) },
            enabled = form.card != CardSlot.Restoring,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.create_publish))
        }
    }
}

// Scrolls to a new message that belongs to no field, once per errorId.
@Composable
private fun Modifier.broughtIntoView(
    form: CreateListingUiState.Form,
    onEvent: (CreateListingEvent) -> Unit,
    hasMessage: Boolean
): Modifier {
    val requester = remember { BringIntoViewRequester() }
    if (hasMessage) {
        LaunchedEffect(form.errorId) {
            if (form.errorId != form.handledErrorId) {
                // The message has to be laid out first.
                withFrameNanos { }
                // Before the scroll, which a newer one cancels.
                onEvent(CreateListingEvent.ErrorHandled(form.errorId))
                requester.bringIntoView()
            }
        }
    }
    return bringIntoViewRequester(requester)
}

// The message of an empty field or a bad price, which ListingFormFields puts above that field.
@Composable
private fun fieldNotice(form: CreateListingUiState.Form, onEvent: (CreateListingEvent) -> Unit): FieldNotice? {
    val field = form.errorField ?: return null
    val message = if (form.error == CreateListingError.InvalidPrice) {
        R.string.create_invalid_price
    } else {
        R.string.create_incomplete
    }
    val notice = Notice(
        message = stringResource(message),
        errorId = form.errorId,
        isHandled = form.errorId == form.handledErrorId,
        onHandled = { onEvent(CreateListingEvent.ErrorHandled(form.errorId)) }
    )
    return FieldNotice(field, notice)
}

private fun fieldActions(onEvent: (CreateListingEvent) -> Unit) = ListingFieldActions(
    onCondition = { onEvent(CreateListingEvent.ConditionChanged(it)) },
    onPrice = { onEvent(CreateListingEvent.PriceChanged(it)) },
    onDescription = { onEvent(CreateListingEvent.DescriptionChanged(it)) },
    onContact = { onEvent(CreateListingEvent.ContactChanged(it)) },
    onOpenToTrade = { onEvent(CreateListingEvent.OpenToTradeChanged(it)) }
)

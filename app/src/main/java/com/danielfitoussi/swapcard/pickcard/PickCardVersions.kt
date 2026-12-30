package com.danielfitoussi.swapcard.pickcard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.listingtext.label
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// The version choice, over the results. The sheet itself answers Back, a swipe down and a tap outside.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VersionSheet(choice: VersionChoice, onEvent: (PickCardEvent) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onEvent(PickCardEvent.CloseVersions) },
        // Never half open: one Back closes it, and Use this card is not left below the edge.
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        VersionContent(choice, onEvent, Modifier.padding(bottom = MaterialTheme.spacing.l))
    }
}

// The tapped card's name and the versions the card source lists for it (M3.1).
@Composable
private fun VersionContent(
    choice: VersionChoice,
    onEvent: (PickCardEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    // The name and the heading scroll with what is under them.
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        Column(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.l, vertical = MaterialTheme.spacing.s),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)
        ) {
            Text(text = choice.card.name, style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.pick_card_version_heading),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
        }
        when (val versions = choice.versions) {
            Versions.Loading -> LoadingIndicator(
                text = stringResource(R.string.pick_card_loading_versions),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.l)
            )
            is Versions.Offered -> VersionOptions(versions, onEvent)
            Versions.Unreachable -> UnreachableCard(onRetry = { onEvent(PickCardEvent.RetryVersions) })
            Versions.Offline -> OfflineCard()
        }
    }
}

@Composable
private fun VersionOptions(offered: Versions.Offered, onEvent: (PickCardEvent) -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
    ) {
        Column(modifier = Modifier.selectableGroup()) {
            offered.versions.forEach { version ->
                VersionRow(
                    version = version,
                    isChosen = version == offered.chosen,
                    onClick = { onEvent(PickCardEvent.VersionChosen(version)) }
                )
            }
        }
        Button(
            onClick = { onEvent(PickCardEvent.UseCard) },
            enabled = offered.chosen != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.pick_card_use))
        }
    }
}

@Composable
private fun VersionRow(version: CardVersion, isChosen: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isChosen, role = Role.RadioButton, onClick = onClick)
            .minimumInteractiveComponentSize(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // The row is the touch target.
        RadioButton(selected = isChosen, onClick = null)
        Text(text = stringResource(version.label), style = MaterialTheme.typography.bodyLarge)
    }
}

// What is in the sheet, on its colour: the sheet opens in a window of its own, with an animation.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VersionPreview(versions: Versions) {
    val card = Card("base1-58", "Pikachu", "Base Set", imageUrl = null)
    PreviewSurface {
        Surface(color = BottomSheetDefaults.ContainerColor) {
            VersionContent(VersionChoice(card, versions), onEvent = {})
        }
    }
}

@ThemePreviews
@Composable
private fun PickCardVersionsLoadingPreview() {
    VersionPreview(Versions.Loading)
}

@ThemePreviews
@Composable
private fun PickCardVersionChoicePreview() {
    VersionPreview(Versions.Offered(listOf(CardVersion.Normal, CardVersion.Reverse), CardVersion.Normal))
}

@ThemePreviews
@Composable
private fun PickCardVersionsUnreachablePreview() {
    VersionPreview(Versions.Unreachable)
}

@ThemePreviews
@Composable
private fun PickCardVersionsOfflinePreview() {
    VersionPreview(Versions.Offline)
}

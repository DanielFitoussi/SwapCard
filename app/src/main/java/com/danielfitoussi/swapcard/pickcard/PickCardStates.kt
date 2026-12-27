package com.danielfitoussi.swapcard.pickcard

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.MessageCardBody
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// The search field and, under it, what the search answered. They scroll together, so a low window
// does not squash the field.
@Composable
internal fun SearchContent(
    search: PickCardUiState.Search,
    listState: LazyListState,
    onEvent: (PickCardEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    // The next results start at the top.
    if (search.results == SearchResults.Searching) {
        LaunchedEffect(Unit) { listState.scrollToItem(0) }
    }
    // A drag by the user hides the keyboard, so more results are in view. A scroll by the app
    // (to the top, or to bring the field into view) is not a drag and keeps it open.
    val focusManager = LocalFocusManager.current
    LaunchedEffect(listState, focusManager) {
        listState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) focusManager.clearFocus()
        }
    }
    var fieldHeight by remember { mutableIntStateOf(0) }
    BoxWithConstraints(modifier = modifier) {
        // What the field, the gap under it and the bottom padding leave free, so the spinner is
        // centred in it and the list does not scroll while everything fits.
        val underField = maxHeight - with(LocalDensity.current) { fieldHeight.toDp() } -
            MaterialTheme.spacing.s - MaterialTheme.spacing.l
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = MaterialTheme.spacing.l),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)
        ) {
            // Always the first item, so typing keeps its focus and the keyboard.
            item(key = SEARCH_FIELD_KEY, contentType = RowType.Field) {
                SearchField(search.query, onEvent, Modifier.onSizeChanged { fieldHeight = it.height })
            }
            results(search.results, underField.coerceAtLeast(0.dp), onEvent)
        }
    }
}

private const val SEARCH_FIELD_KEY = "search-field"

// The kinds of row in the search list (SL5).
private enum class RowType { Field, Card, State }

@Composable
private fun SearchField(query: String, onEvent: (PickCardEvent) -> Unit, modifier: Modifier = Modifier) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = { onEvent(PickCardEvent.QueryChanged(it)) },
        label = { Text(text = stringResource(R.string.pick_card_search_hint)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            // Hides the keyboard, so the results are in view.
            focusManager.clearFocus()
            onEvent(PickCardEvent.Search)
        }),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.l, vertical = MaterialTheme.spacing.s)
    )
}

private fun LazyListScope.results(results: SearchResults, spinnerHeight: Dp, onEvent: (PickCardEvent) -> Unit) {
    when (results) {
        SearchResults.Empty -> item(contentType = RowType.State) { Hint(R.string.pick_card_prompt) }
        SearchResults.Searching -> item(contentType = RowType.State) {
            LoadingIndicator(
                text = stringResource(R.string.pick_card_searching),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = spinnerHeight)
            )
        }
        is SearchResults.Found ->
            items(results.cards, key = { it.id }, contentType = { RowType.Card }) { card -> CardRow(card, onEvent) }
        SearchResults.NoMatch -> item(contentType = RowType.State) { Hint(R.string.pick_card_no_match) }
        SearchResults.Unreachable -> item(contentType = RowType.State) {
            UnreachableCard(onRetry = { onEvent(PickCardEvent.Search) })
        }
        SearchResults.Offline -> item(contentType = RowType.State) { OfflineCard() }
    }
}

@Composable
private fun Hint(text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(MaterialTheme.spacing.l)
    )
}

@Composable
private fun CardRow(card: Card, onEvent: (PickCardEvent) -> Unit) {
    Card(
        onClick = { onEvent(PickCardEvent.CardTapped(card)) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.l)
    ) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.l)) {
            Text(text = card.name, style = MaterialTheme.typography.titleMedium)
            Text(text = card.setName, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun UnreachableCard(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    MessageCardBody(modifier, colors) {
        Text(text = stringResource(R.string.pick_card_unreachable), style = MaterialTheme.typography.bodyMedium)
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}

@Composable
internal fun OfflineCard(modifier: Modifier = Modifier) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    MessageCardBody(modifier, colors) {
        Text(text = stringResource(R.string.pick_card_offline), style = MaterialTheme.typography.bodyMedium)
    }
}

private val PreviewCards = listOf(
    Card("base1-4", "Charizard", "Base Set"),
    Card("base1-58", "Pikachu", "Base Set")
)

@ThemePreviews
@Composable
private fun PickCardResultsPreview() {
    PickScreenPreview(PickCardUiState.Search("Pika", SearchResults.Found(PreviewCards)))
}

@ThemePreviews
@Composable
private fun PickCardNoMatchPreview() {
    PickScreenPreview(PickCardUiState.Search("Zzz", SearchResults.NoMatch))
}

@ThemePreviews
@Composable
private fun PickCardUnreachablePreview() {
    PickScreenPreview(PickCardUiState.Search("Pika", SearchResults.Unreachable))
}

@ThemePreviews
@Composable
private fun PickCardOfflinePreview() {
    PickScreenPreview(PickCardUiState.Search("Pika", SearchResults.Offline))
}

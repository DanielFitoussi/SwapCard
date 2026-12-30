package com.danielfitoussi.swapcard.pickcard

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.ui.CardThumbnail
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.MessageCardBody
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// The rows under the search field: what the search answered.
internal fun LazyListScope.results(results: SearchResults, spinnerHeight: Dp, onEvent: (PickCardEvent) -> Unit) {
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
        is SearchResults.Found -> {
            items(results.cards, key = { it.id }, contentType = { RowType.Card }) { card -> CardRow(card, onEvent) }
            more(results.more, onEvent)
        }
        SearchResults.NoMatch -> item(contentType = RowType.State) { Hint(R.string.pick_card_no_match) }
        SearchResults.Unreachable -> item(contentType = RowType.State) {
            UnreachableCard(onRetry = { onEvent(PickCardEvent.Search) })
        }
        SearchResults.Offline -> item(contentType = RowType.State) { OfflineCard() }
    }
}

// The kinds of row in the search list (SL5).
internal enum class RowType { Field, Card, State }

// The row after the last shown card. The end of the results has no text.
private fun LazyListScope.more(more: MoreResults, onEvent: (PickCardEvent) -> Unit) {
    when (more) {
        MoreResults.Loading -> item(contentType = RowType.State) {
            LoadingIndicator(
                text = stringResource(R.string.pick_card_loading_more),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.l)
            )
        }
        MoreResults.Failed -> item(contentType = RowType.State) {
            RetryCard(R.string.pick_card_load_more_failed, onRetry = { onEvent(PickCardEvent.LoadMore) })
        }
        MoreResults.Idle, MoreResults.End -> Unit
    }
}

@Composable
private fun Hint(@StringRes text: Int) {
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
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.l),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardThumbnail(card.imageUrl, cardName = card.name)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = card.name, style = MaterialTheme.typography.titleMedium)
                Text(text = card.setName, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
internal fun UnreachableCard(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    RetryCard(R.string.pick_card_unreachable, onRetry, modifier)
}

@Composable
private fun RetryCard(@StringRes message: Int, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    MessageCardBody(modifier, colors) {
        Text(text = stringResource(message), style = MaterialTheme.typography.bodyMedium)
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
    Card("base1-4", "Charizard", "Base Set", imageUrl = null),
    Card("base1-58", "Pikachu", "Base Set", imageUrl = null)
)

@ThemePreviews
@Composable
private fun PickCardResultsPreview() {
    PickScreenPreview(PickCardUiState.Search("Pika", SearchResults.Found(PreviewCards)))
}

@ThemePreviews
@Composable
private fun PickCardLoadingMorePreview() {
    PickScreenPreview(PickCardUiState.Search("Pika", SearchResults.Found(PreviewCards, MoreResults.Loading)))
}

@ThemePreviews
@Composable
private fun PickCardLoadMoreFailedPreview() {
    PickScreenPreview(PickCardUiState.Search("Pika", SearchResults.Found(PreviewCards, MoreResults.Failed)))
}

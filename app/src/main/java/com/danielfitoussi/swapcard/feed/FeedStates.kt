package com.danielfitoussi.swapcard.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.theme.spacing

// The Feed without a list: loading, empty and failed. FeedScreen previews each of them.

@Composable
internal fun FeedLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(text = stringResource(R.string.feed_loading), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun FeedEmpty(modifier: Modifier = Modifier) {
    MessageCard(modifier) {
        Text(text = stringResource(R.string.feed_empty_title), style = MaterialTheme.typography.headlineSmall)
        Text(text = stringResource(R.string.feed_empty_text), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun FeedError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    MessageCard(modifier, colors) {
        Text(text = stringResource(R.string.feed_load_error), style = MaterialTheme.typography.bodyMedium)
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun MessageCard(
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.cardColors(),
    content: @Composable () -> Unit
) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        Card(
            colors = colors,
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.l)
        ) {
            Column(
                modifier = Modifier.padding(MaterialTheme.spacing.l),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)
            ) {
                content()
            }
        }
    }
}

package com.danielfitoussi.swapcard.feed

import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.MessageCard

// The Feed without a list: loading, empty and failed. FeedScreen previews each of them.

@Composable
internal fun FeedLoading(modifier: Modifier = Modifier) {
    LoadingIndicator(text = stringResource(R.string.feed_loading), modifier = modifier)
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

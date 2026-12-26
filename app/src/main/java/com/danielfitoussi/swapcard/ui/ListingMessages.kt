package com.danielfitoussi.swapcard.ui

import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

// The messages a screen of one listing shows in place of it.

@Composable
fun ListingLoadError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    MessageCard(modifier, colors) {
        Text(text = stringResource(R.string.listing_load_error), style = MaterialTheme.typography.bodyMedium)
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}

// The listing cannot be shown or edited any more; the button leaves the screen.
@Composable
fun ListingGoneMessage(
    title: String,
    buttonLabel: String,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null
) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    MessageCard(modifier, colors) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        if (text != null) Text(text = text, style = MaterialTheme.typography.bodyMedium)
        Button(onClick = dropUnlessResumed(block = onLeave)) {
            Text(text = buttonLabel)
        }
    }
}

@ThemePreviews
@Composable
private fun ListingLoadErrorPreview() {
    PreviewSurface { ListingLoadError(onRetry = {}) }
}

@ThemePreviews
@Composable
private fun ListingGoneMessagePreview() {
    PreviewSurface {
        ListingGoneMessage(
            title = stringResource(R.string.listing_unavailable),
            buttonLabel = stringResource(R.string.listing_back_to_listings),
            onLeave = {}
        )
    }
}

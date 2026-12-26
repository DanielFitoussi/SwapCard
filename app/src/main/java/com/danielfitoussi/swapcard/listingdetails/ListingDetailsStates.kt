package com.danielfitoussi.swapcard.listingdetails

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.ListingAction
import com.danielfitoussi.swapcard.ui.MessageCard
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
internal fun ListingLoadError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    MessageCard(modifier, colors) {
        Text(text = stringResource(R.string.listing_load_error), style = MaterialTheme.typography.bodyMedium)
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}

@Composable
internal fun ListingUnavailable(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    MessageCard(modifier, colors) {
        Text(text = stringResource(R.string.listing_unavailable), style = MaterialTheme.typography.headlineSmall)
        Button(onClick = dropUnlessResumed(block = onBack)) {
            Text(text = stringResource(R.string.listing_back_to_listings))
        }
    }
}

// Shows nothing until an action waits to be confirmed.
@Composable
internal fun ListingActionDialog(state: ListingDetailsUiState.Content, onEvent: (ListingDetailsEvent) -> Unit) {
    val action = state.dialog ?: return
    val isDelete = action == ListingAction.Delete
    val title = if (isDelete) R.string.listing_delete_title else R.string.listing_sold_title
    val text = if (isDelete) R.string.listing_delete_text else R.string.listing_sold_text
    val confirm = if (isDelete) R.string.action_delete else R.string.action_mark_as_sold
    AlertDialog(
        onDismissRequest = { onEvent(ListingDetailsEvent.DismissDialog) },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text(text = stringResource(title), style = MaterialTheme.typography.titleLarge) },
        text = { Text(text = stringResource(text), style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = { onEvent(ListingDetailsEvent.ConfirmDialog) }, enabled = !state.isWorking) {
                Text(text = stringResource(confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(ListingDetailsEvent.DismissDialog) }, enabled = !state.isWorking) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}

@ThemePreviews
@Composable
private fun ListingDetailsErrorPreview() {
    PreviewSurface { ListingLoadError(onRetry = {}) }
}

@ThemePreviews
@Composable
private fun ListingDetailsUnavailablePreview() {
    PreviewSurface { ListingUnavailable(onBack = {}) }
}

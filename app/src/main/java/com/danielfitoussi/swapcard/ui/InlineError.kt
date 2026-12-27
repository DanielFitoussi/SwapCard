package com.danielfitoussi.swapcard.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// A message above a form, which stays usable. A screen reader announces it; action is a button under the text.
@Composable
fun InlineError(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(MaterialTheme.spacing.m)
        )
        if (action != null) {
            Box(
                modifier = Modifier.padding(
                    start = MaterialTheme.spacing.m,
                    end = MaterialTheme.spacing.m,
                    bottom = MaterialTheme.spacing.m
                )
            ) {
                action()
            }
        }
    }
}

@ThemePreviews
@Composable
private fun InlineErrorPreview() {
    PreviewSurface { InlineError(text = stringResource(R.string.profile_save_failed)) }
}

@ThemePreviews
@Composable
private fun InlineErrorWithActionPreview() {
    PreviewSurface {
        InlineError(text = stringResource(R.string.pick_card_unreachable)) {
            OutlinedButton(onClick = {}) {
                Text(text = stringResource(R.string.action_retry))
            }
        }
    }
}

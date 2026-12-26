package com.danielfitoussi.swapcard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// A tag that states something about a listing. It is not an action, so it is not clickable.
// A muted tag is for Sold, the other colours for Active and Open to trade (DESIGN.md).
@Composable
fun StatusTag(text: String, muted: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (muted) scheme.surfaceContainerHighest else scheme.tertiaryContainer,
        contentColor = if (muted) scheme.onSurfaceVariant else scheme.onTertiaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.s, vertical = MaterialTheme.spacing.xs)
        )
    }
}

@ThemePreviews
@Composable
private fun StatusTagPreview() {
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
            StatusTag(text = stringResource(R.string.listing_open_to_trade), muted = false)
            StatusTag(text = stringResource(R.string.listing_sold), muted = true)
        }
    }
}

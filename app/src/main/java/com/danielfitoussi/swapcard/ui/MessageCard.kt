package com.danielfitoussi.swapcard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// A message in place of a list, for example when it is empty or could not load.
@Composable
fun MessageCard(
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.cardColors(),
    content: @Composable () -> Unit
) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        MessageCardBody(colors = colors, content = content)
    }
}

// The card without its own scrolling, for a place that already scrolls.
@Composable
fun MessageCardBody(
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.cardColors(),
    content: @Composable () -> Unit
) {
    Card(
        colors = colors,
        modifier = modifier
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

@ThemePreviews
@Composable
private fun MessageCardPreview() {
    PreviewSurface {
        MessageCard {
            Text(text = stringResource(R.string.feed_empty_title), style = MaterialTheme.typography.headlineSmall)
            Text(text = stringResource(R.string.feed_empty_text), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

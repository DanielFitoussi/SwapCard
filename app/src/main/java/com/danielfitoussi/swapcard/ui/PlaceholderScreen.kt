package com.danielfitoussi.swapcard.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.theme.SwapCardTheme
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// The shared layout of the screens until their real content is built.
@Composable
fun PlaceholderScreen(
    @StringRes title: Int,
    modifier: Modifier = Modifier,
    detail: String? = null,
    actions: List<PlaceholderAction> = emptyList()
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.l),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
        ) {
            Text(text = stringResource(title), style = MaterialTheme.typography.headlineSmall)
            if (detail != null) {
                Text(text = detail, style = MaterialTheme.typography.bodyLarge)
            }
            actions.forEach { action ->
                // A second tap during a screen change is ignored.
                Button(onClick = dropUnlessResumed(block = action.onClick)) {
                    Text(text = stringResource(action.label))
                }
            }
        }
    }
}

class PlaceholderAction(@param:StringRes val label: Int, val onClick: () -> Unit)

// Dynamic color is off in the previews, so that they show our own schemes.
@Composable
fun PreviewSurface(content: @Composable () -> Unit) {
    SwapCardTheme(dynamicColor = false) {
        Surface(content = content)
    }
}

@ThemePreviews
@Composable
private fun PlaceholderScreenPreview() {
    PreviewSurface {
        PlaceholderScreen(
            title = R.string.screen_feed_title,
            actions = listOf(PlaceholderAction(R.string.temporary_open_listing) {})
        )
    }
}

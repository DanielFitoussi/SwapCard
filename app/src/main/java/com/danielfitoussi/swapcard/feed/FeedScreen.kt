package com.danielfitoussi.swapcard.feed

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PlaceholderAction
import com.danielfitoussi.swapcard.ui.PlaceholderScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun FeedScreen(onEvent: (FeedEvent) -> Unit, modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = R.string.screen_feed_title,
        modifier = modifier,
        actions = listOf(
            PlaceholderAction(R.string.temporary_create_listing) { onEvent(FeedEvent.CreateListing) },
            PlaceholderAction(R.string.temporary_open_listing) { onEvent(FeedEvent.OpenListing) }
        )
    )
}

enum class FeedEvent { CreateListing, OpenListing }

@ThemePreviews
@Composable
private fun FeedScreenPreview() {
    PreviewSurface { FeedScreen(onEvent = {}) }
}

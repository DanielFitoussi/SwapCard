package com.danielfitoussi.swapcard.createlisting

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PlaceholderAction
import com.danielfitoussi.swapcard.ui.PlaceholderScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun CreateListingScreen(onEvent: (CreateListingEvent) -> Unit, modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = R.string.screen_create_listing_title,
        modifier = modifier,
        actions = listOf(
            PlaceholderAction(R.string.temporary_choose_card) { onEvent(CreateListingEvent.ChooseCard) },
            PlaceholderAction(R.string.temporary_publish) { onEvent(CreateListingEvent.Publish) }
        )
    )
}

enum class CreateListingEvent { ChooseCard, Publish }

@ThemePreviews
@Composable
private fun CreateListingScreenPreview() {
    PreviewSurface { CreateListingScreen(onEvent = {}) }
}

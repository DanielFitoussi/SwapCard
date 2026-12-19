package com.danielfitoussi.swapcard.mylistings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PlaceholderAction
import com.danielfitoussi.swapcard.ui.PlaceholderScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun MyListingsScreen(onEvent: (MyListingsEvent) -> Unit, modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = R.string.screen_my_listings_title,
        modifier = modifier,
        actions = listOf(
            PlaceholderAction(R.string.temporary_create_listing) { onEvent(MyListingsEvent.CreateListing) },
            PlaceholderAction(R.string.temporary_open_listing) { onEvent(MyListingsEvent.OpenListing) },
            PlaceholderAction(R.string.temporary_edit) { onEvent(MyListingsEvent.Edit) }
        )
    )
}

enum class MyListingsEvent { CreateListing, OpenListing, Edit }

@ThemePreviews
@Composable
private fun MyListingsScreenPreview() {
    PreviewSurface { MyListingsScreen(onEvent = {}) }
}

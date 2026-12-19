package com.danielfitoussi.swapcard.editlisting

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PlaceholderScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun EditListingScreen(listingId: String, modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = R.string.screen_edit_listing_title,
        modifier = modifier,
        detail = stringResource(R.string.placeholder_listing_id, listingId)
    )
}

@ThemePreviews
@Composable
private fun EditListingScreenPreview() {
    PreviewSurface { EditListingScreen(listingId = "temporary-listing") }
}

package com.danielfitoussi.swapcard.listingdetails

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PlaceholderAction
import com.danielfitoussi.swapcard.ui.PlaceholderScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun ListingDetailsScreen(
    listingId: String,
    onEvent: (ListingDetailsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    PlaceholderScreen(
        title = R.string.screen_listing_details_title,
        modifier = modifier,
        detail = stringResource(R.string.placeholder_listing_id, listingId),
        actions = listOf(
            PlaceholderAction(R.string.temporary_edit) { onEvent(ListingDetailsEvent.Edit) }
        )
    )
}

enum class ListingDetailsEvent { Edit }

@ThemePreviews
@Composable
private fun ListingDetailsScreenPreview() {
    PreviewSurface { ListingDetailsScreen(listingId = "temporary-listing", onEvent = {}) }
}

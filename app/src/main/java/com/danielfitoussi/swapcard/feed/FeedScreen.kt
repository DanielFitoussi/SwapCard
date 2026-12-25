package com.danielfitoussi.swapcard.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    uiState: FeedUiState,
    onEvent: (FeedEvent) -> Unit,
    onCreateListing: () -> Unit,
    onOpenListing: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(text = stringResource(R.string.screen_feed_title)) }) },
        floatingActionButton = { NewListingButton(onCreateListing) }
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            FeedUiState.Loading -> FeedLoading(content)
            FeedUiState.Empty -> FeedEmpty(content)
            FeedUiState.Error -> FeedError(onRetry = { onEvent(FeedEvent.Retry) }, modifier = content)
            is FeedUiState.Content -> FeedList(uiState, onOpenListing, content)
        }
    }
}

@Composable
private fun NewListingButton(onClick: () -> Unit) {
    // A second tap during a screen change is ignored.
    FloatingActionButton(onClick = dropUnlessResumed(block = onClick)) {
        Icon(
            painter = painterResource(R.drawable.ic_add),
            contentDescription = stringResource(R.string.feed_new_listing)
        )
    }
}

@Composable
private fun FeedList(state: FeedUiState.Content, onOpenListing: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        // The bottom space keeps the last row clear of the FAB.
        contentPadding = PaddingValues(
            start = MaterialTheme.spacing.l,
            top = MaterialTheme.spacing.l,
            end = MaterialTheme.spacing.l,
            bottom = MaterialTheme.spacing.xxl * 3
        ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)
    ) {
        items(state.listings, key = { it.id }) { listing ->
            ListingRow(listing = listing, onClick = dropUnlessResumed { onOpenListing(listing.id) })
        }
    }
}

@Composable
private fun FeedPreview(uiState: FeedUiState) {
    PreviewSurface {
        FeedScreen(uiState = uiState, onEvent = {}, onCreateListing = {}, onOpenListing = {})
    }
}

@ThemePreviews
@Composable
private fun FeedContentPreview() {
    FeedPreview(FeedUiState.Content(listOf(PreviewListing)))
}

@ThemePreviews
@Composable
private fun FeedLoadingPreview() {
    FeedPreview(FeedUiState.Loading)
}

@ThemePreviews
@Composable
private fun FeedEmptyPreview() {
    FeedPreview(FeedUiState.Empty)
}

@ThemePreviews
@Composable
private fun FeedErrorPreview() {
    FeedPreview(FeedUiState.Error)
}

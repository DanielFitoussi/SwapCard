package com.danielfitoussi.swapcard.mylistings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.MessageCard
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyListingsScreen(
    uiState: MyListingsUiState,
    onEvent: (MyListingsEvent) -> Unit,
    navigation: MyListingsNavigation,
    modifier: Modifier = Modifier
) {
    val snackbar = remember { SnackbarHostState() }
    // Shown once, then reported (A3).
    if ((uiState as? MyListingsUiState.Content)?.justPublished == true) {
        val message = stringResource(R.string.listing_published)
        LaunchedEffect(Unit) {
            // Leaving the screen counts as shown, so a cancelled effect reports it too.
            // A rotation while the snackbar shows therefore ends it, which is accepted.
            try {
                snackbar.showSnackbar(message)
            } finally {
                onEvent(MyListingsEvent.PublishedShown)
            }
        }
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(text = stringResource(R.string.screen_my_listings_title)) }) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            MyListingsUiState.Loading ->
                LoadingIndicator(text = stringResource(R.string.my_listings_loading), modifier = content)
            MyListingsUiState.Empty -> MyListingsEmpty(navigation.onCreateListing, content)
            MyListingsUiState.Error ->
                MyListingsError(onRetry = { onEvent(MyListingsEvent.Retry) }, modifier = content)
            is MyListingsUiState.Content -> MyListingsList(uiState, navigation, content)
        }
    }
}

@Composable
private fun MyListingsList(
    state: MyListingsUiState.Content,
    navigation: MyListingsNavigation,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)
    ) {
        items(state.listings, key = { it.id }) { listing ->
            OwnListingRow(
                listing = listing,
                // A second tap during a screen change is ignored.
                onOpen = dropUnlessResumed { navigation.onOpenListing(listing.id) },
                onEdit = dropUnlessResumed { navigation.onEditListing(listing.id) }
            )
        }
    }
}

@Composable
private fun MyListingsEmpty(onCreateListing: () -> Unit, modifier: Modifier = Modifier) {
    MessageCard(modifier) {
        Text(text = stringResource(R.string.my_listings_empty_title), style = MaterialTheme.typography.headlineSmall)
        Text(text = stringResource(R.string.my_listings_empty_text), style = MaterialTheme.typography.bodyMedium)
        Button(onClick = dropUnlessResumed(block = onCreateListing)) {
            Text(text = stringResource(R.string.my_listings_create))
        }
    }
}

@Composable
private fun MyListingsError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    MessageCard(modifier, colors) {
        Text(text = stringResource(R.string.my_listings_load_error), style = MaterialTheme.typography.bodyMedium)
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun MyListingsPreview(uiState: MyListingsUiState) {
    PreviewSurface {
        MyListingsScreen(
            uiState = uiState,
            onEvent = {},
            navigation = MyListingsNavigation(onCreateListing = {}, onOpenListing = {}, onEditListing = {})
        )
    }
}

@ThemePreviews
@Composable
private fun MyListingsContentPreview() {
    MyListingsPreview(MyListingsUiState.Content(PreviewOwnListings))
}

// The snackbar is shown by an effect, so it appears only in a running preview.
@ThemePreviews
@Composable
private fun MyListingsPublishedPreview() {
    MyListingsPreview(MyListingsUiState.Content(PreviewOwnListings, justPublished = true))
}

@ThemePreviews
@Composable
private fun MyListingsLoadingPreview() {
    MyListingsPreview(MyListingsUiState.Loading)
}

@ThemePreviews
@Composable
private fun MyListingsEmptyPreview() {
    MyListingsPreview(MyListingsUiState.Empty)
}

@ThemePreviews
@Composable
private fun MyListingsErrorPreview() {
    MyListingsPreview(MyListingsUiState.Error)
}

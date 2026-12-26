package com.danielfitoussi.swapcard.editlisting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.ListingGoneMessage
import com.danielfitoussi.swapcard.ui.ListingLoadError
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditListingScreen(
    uiState: EditListingUiState,
    onEvent: (EditListingEvent) -> Unit,
    navigation: EditListingNavigation,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.screen_edit_listing_title)) },
                navigationIcon = { CloseArrow(onClose = navigation.onClose) }
            )
        }
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        EditListingBody(uiState, onEvent, navigation, content)
    }
}

@Composable
private fun EditListingBody(
    uiState: EditListingUiState,
    onEvent: (EditListingEvent) -> Unit,
    navigation: EditListingNavigation,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        EditListingUiState.Loading ->
            LoadingIndicator(text = stringResource(R.string.listing_loading), modifier = modifier)
        EditListingUiState.LoadError ->
            ListingLoadError(onRetry = { onEvent(EditListingEvent.Retry) }, modifier = modifier)
        EditListingUiState.Sold -> ListingGoneMessage(
            title = stringResource(R.string.edit_sold_title),
            buttonLabel = stringResource(R.string.listing_back_to_my_listings),
            onLeave = navigation.onBackToMyListings,
            modifier = modifier,
            text = stringResource(R.string.edit_sold_text)
        )
        EditListingUiState.Gone -> ListingGoneMessage(
            title = stringResource(R.string.listing_unavailable),
            buttonLabel = stringResource(R.string.listing_back_to_my_listings),
            onLeave = navigation.onBackToMyListings,
            modifier = modifier
        )
        EditListingUiState.Saved -> {
            LaunchedEffect(Unit) { navigation.onSaved() }
            Box(modifier = modifier)
        }
        is EditListingUiState.Form ->
            if (uiState.isSaving) {
                LoadingIndicator(text = stringResource(R.string.action_saving), modifier = modifier)
            } else {
                EditListingForm(uiState, onEvent, modifier)
            }
    }
}

@Composable
private fun CloseArrow(onClose: () -> Unit) {
    IconButton(onClick = dropUnlessResumed(block = onClose)) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.action_close),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun EditScreenPreview(uiState: EditListingUiState) {
    PreviewSurface {
        EditListingScreen(
            uiState = uiState,
            onEvent = {},
            navigation = EditListingNavigation(onClose = {}, onSaved = {}, onBackToMyListings = {})
        )
    }
}

@ThemePreviews
@Composable
private fun EditListingLoadingPreview() {
    EditScreenPreview(EditListingUiState.Loading)
}

@ThemePreviews
@Composable
private fun EditListingLoadErrorPreview() {
    EditScreenPreview(EditListingUiState.LoadError)
}

@ThemePreviews
@Composable
private fun EditListingSoldPreview() {
    EditScreenPreview(EditListingUiState.Sold)
}

@ThemePreviews
@Composable
private fun EditListingGonePreview() {
    EditScreenPreview(EditListingUiState.Gone)
}

@ThemePreviews
@Composable
private fun EditListingSavedPreview() {
    EditScreenPreview(EditListingUiState.Saved)
}

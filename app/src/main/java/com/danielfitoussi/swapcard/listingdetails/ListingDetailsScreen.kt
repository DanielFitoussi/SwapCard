package com.danielfitoussi.swapcard.listingdetails

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.ListingAction
import com.danielfitoussi.swapcard.ui.ListingLoadError
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailsScreen(
    uiState: ListingDetailsUiState,
    onEvent: (ListingDetailsEvent) -> Unit,
    navigation: ListingDetailsNavigation,
    modifier: Modifier = Modifier
) {
    val snackbar = remember { SnackbarHostState() }
    FailureMessage(uiState, snackbar, onEvent)
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.screen_listing_details_title)) },
                navigationIcon = { BackArrow(onBack = navigation.onBack) }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            ListingDetailsUiState.Loading ->
                LoadingIndicator(text = stringResource(R.string.listing_loading), modifier = content)
            ListingDetailsUiState.Error ->
                ListingLoadError(onRetry = { onEvent(ListingDetailsEvent.Retry) }, modifier = content)
            ListingDetailsUiState.Unavailable -> ListingUnavailable(navigation.onBack, content)
            ListingDetailsUiState.Deleted -> {
                LaunchedEffect(Unit) { navigation.onDeleted() }
                Box(modifier = content)
            }
            is ListingDetailsUiState.Content -> {
                ListingDetailsContent(uiState, onEvent, navigation.onEdit, content)
                ListingActionDialog(uiState, onEvent)
            }
        }
    }
}

@Composable
private fun BackArrow(onBack: () -> Unit) {
    IconButton(onClick = dropUnlessResumed(block = onBack)) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = stringResource(R.string.action_back),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Shows a failed delete or mark as sold once, then reports it (A3).
@Composable
private fun FailureMessage(
    uiState: ListingDetailsUiState,
    snackbar: SnackbarHostState,
    onEvent: (ListingDetailsEvent) -> Unit
) {
    val failed = (uiState as? ListingDetailsUiState.Content)?.failed ?: return
    val message = stringResource(
        if (failed == ListingAction.Delete) R.string.listing_delete_failed else R.string.listing_sold_failed
    )
    LaunchedEffect(failed) {
        snackbar.showSnackbar(message)
        onEvent(ListingDetailsEvent.FailureShown)
    }
}

@Composable
private fun DetailsPreview(uiState: ListingDetailsUiState) {
    PreviewSurface {
        ListingDetailsScreen(
            uiState = uiState,
            onEvent = {},
            navigation = ListingDetailsNavigation(onBack = {}, onEdit = {}, onDeleted = {})
        )
    }
}

@ThemePreviews
@Composable
private fun ListingDetailsLoadingPreview() {
    DetailsPreview(ListingDetailsUiState.Loading)
}

@ThemePreviews
@Composable
private fun ListingDetailsDeletedPreview() {
    DetailsPreview(ListingDetailsUiState.Deleted)
}

@ThemePreviews
@Composable
private fun ListingDetailsConfirmDeletePreview() {
    DetailsPreview(PreviewOwnContent.copy(dialog = ListingAction.Delete))
}

@ThemePreviews
@Composable
private fun ListingDetailsConfirmSoldPreview() {
    DetailsPreview(PreviewOwnContent.copy(dialog = ListingAction.MarkAsSold))
}

@ThemePreviews
@Composable
private fun ListingDetailsWorkingPreview() {
    DetailsPreview(PreviewOwnContent.copy(dialog = ListingAction.Delete, isWorking = true))
}

// The snackbar is shown by an effect, so it appears only in a running preview.
@ThemePreviews
@Composable
private fun ListingDetailsDeleteFailedPreview() {
    DetailsPreview(PreviewOwnContent.copy(failed = ListingAction.Delete))
}

package com.danielfitoussi.swapcard.pickcard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.BackArrow
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickCardScreen(
    uiState: PickCardUiState,
    onEvent: (PickCardEvent) -> Unit,
    onBack: () -> Unit,
    onCardUsed: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Kept here, so the results are where they were after a version choice is closed.
    val listState = rememberLazyListState()
    val isChoosingVersion = uiState is PickCardUiState.VersionChoice
    // In Version choice, Back and the arrow return to the results (docs/navigation.md section 4).
    BackHandler(enabled = isChoosingVersion) { onEvent(PickCardEvent.CloseVersions) }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.screen_pick_card_title)) },
                navigationIcon = {
                    BackArrow(
                        onBack = { if (isChoosingVersion) onEvent(PickCardEvent.CloseVersions) else onBack() }
                    )
                }
            )
        }
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
            .imePadding()
        PickCardBody(uiState, listState, onEvent, onCardUsed, content)
    }
}

@Composable
private fun PickCardBody(
    uiState: PickCardUiState,
    listState: LazyListState,
    onEvent: (PickCardEvent) -> Unit,
    onCardUsed: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        is PickCardUiState.Search -> SearchContent(uiState, listState, onEvent, modifier)
        is PickCardUiState.VersionChoice -> VersionContent(uiState, onEvent, modifier)
        PickCardUiState.Used -> {
            LaunchedEffect(Unit) { onCardUsed() }
            Box(modifier = modifier)
        }
    }
}

@Composable
internal fun PickScreenPreview(uiState: PickCardUiState) {
    PreviewSurface { PickCardScreen(uiState = uiState, onEvent = {}, onBack = {}, onCardUsed = {}) }
}

@ThemePreviews
@Composable
private fun PickCardEmptyPreview() {
    PickScreenPreview(PickCardUiState.Search())
}

@ThemePreviews
@Composable
private fun PickCardSearchingPreview() {
    PickScreenPreview(PickCardUiState.Search("Pika", SearchResults.Searching))
}

@ThemePreviews
@Composable
private fun PickCardUsedPreview() {
    PickScreenPreview(PickCardUiState.Used)
}

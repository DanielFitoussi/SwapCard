package com.danielfitoussi.swapcard.createlisting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.CloseArrow
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.PreviewSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateListingScreen(
    uiState: CreateListingUiState,
    onEvent: (CreateListingEvent) -> Unit,
    navigation: CreateListingNavigation,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.screen_create_listing_title)) },
                navigationIcon = { CloseArrow(onClose = navigation.onClose) }
            )
        }
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            CreateListingUiState.Published -> {
                LaunchedEffect(Unit) { navigation.onPublished() }
                Box(modifier = content)
            }
            is CreateListingUiState.Form ->
                if (uiState.isPublishing) {
                    LoadingIndicator(text = stringResource(R.string.create_publishing), modifier = content)
                } else {
                    CreateListingForm(uiState, onEvent, navigation.onChooseCard, content)
                }
        }
    }
}

// The previews are in CreateListingPreviews.kt.
@Composable
internal fun CreateScreenPreview(uiState: CreateListingUiState) {
    PreviewSurface {
        CreateListingScreen(
            uiState = uiState,
            onEvent = {},
            navigation = CreateListingNavigation(onClose = {}, onChooseCard = {}, onPublished = {})
        )
    }
}

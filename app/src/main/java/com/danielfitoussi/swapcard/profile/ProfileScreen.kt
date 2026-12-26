package com.danielfitoussi.swapcard.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.InlineError
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onEvent: (ProfileEvent) -> Unit,
    onLogOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(text = stringResource(R.string.screen_profile_title)) }) }
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            ProfileUiState.Loading ->
                LoadingIndicator(text = stringResource(R.string.profile_loading), modifier = content)
            ProfileUiState.LoadError ->
                ProfileLoadError(onRetry = { onEvent(ProfileEvent.Retry) }, modifier = content)
            is ProfileUiState.Form -> ProfileForm(uiState, onEvent, onLogOut, content)
        }
    }
}

@Composable
private fun ProfileForm(
    form: ProfileUiState.Form,
    onEvent: (ProfileEvent) -> Unit,
    onLogOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (form.error) {
            SaveError.EmptyName -> InlineError(stringResource(R.string.profile_empty_name))
            SaveError.SaveFailed -> InlineError(stringResource(R.string.profile_save_failed))
            null -> Unit
        }
        ProfilePicture()
        OutlinedTextField(
            value = form.name,
            onValueChange = { onEvent(ProfileEvent.NameChanged(it)) },
            label = { Text(text = stringResource(R.string.profile_name_label)) },
            enabled = !form.isSaving,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (form.isSaving) {
            LoadingIndicator(text = stringResource(R.string.action_saving))
        } else {
            Button(onClick = { onEvent(ProfileEvent.Save) }) {
                Text(text = stringResource(R.string.action_save))
            }
        }
        // A second tap during a screen change is ignored. The ViewModel outlives the log out, so it is reset first.
        TextButton(
            onClick = dropUnlessResumed {
                onEvent(ProfileEvent.ResetForm)
                onLogOut()
            }
        ) {
            Text(text = stringResource(R.string.profile_log_out))
        }
    }
}

@Composable
private fun ProfilePreview(uiState: ProfileUiState) {
    PreviewSurface { ProfileScreen(uiState = uiState, onEvent = {}, onLogOut = {}) }
}

@ThemePreviews
@Composable
private fun ProfileContentPreview() {
    ProfilePreview(ProfileUiState.Form("Alex Rivera"))
}

@ThemePreviews
@Composable
private fun ProfileLoadingPreview() {
    ProfilePreview(ProfileUiState.Loading)
}

@ThemePreviews
@Composable
private fun ProfileLoadErrorPreview() {
    ProfilePreview(ProfileUiState.LoadError)
}

@ThemePreviews
@Composable
private fun ProfileSavingPreview() {
    ProfilePreview(ProfileUiState.Form("Alex Rivera", isSaving = true))
}

@ThemePreviews
@Composable
private fun ProfileEmptyNamePreview() {
    ProfilePreview(ProfileUiState.Form("", error = SaveError.EmptyName))
}

@ThemePreviews
@Composable
private fun ProfileSaveFailedPreview() {
    ProfilePreview(ProfileUiState.Form("Alex Rivera", error = SaveError.SaveFailed))
}

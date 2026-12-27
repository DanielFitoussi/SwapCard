package com.danielfitoussi.swapcard.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.AccountField
import com.danielfitoussi.swapcard.ui.BackArrow
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.Notice
import com.danielfitoussi.swapcard.ui.NoticedField
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    uiState: SignUpUiState,
    onEvent: (SignUpEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.screen_sign_up_title)) },
                navigationIcon = { BackArrow(onBack) }
            )
        }
    ) { innerPadding ->
        SignUpForm(
            uiState,
            onEvent,
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

// One column, so the fields, messages and button scroll together above the keyboard.
@Composable
private fun SignUpForm(uiState: SignUpUiState, onEvent: (SignUpEvent) -> Unit, modifier: Modifier = Modifier) {
    val enabled = !uiState.isSigningUp
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NoticedField(signUpNotice(uiState, AccountField.Name, onEvent)) {
            NameField(uiState.name, { name -> onEvent(SignUpEvent.NameChanged(name)) }, enabled, it)
        }
        NoticedField(signUpNotice(uiState, AccountField.Email, onEvent)) {
            EmailField(uiState.email, { email -> onEvent(SignUpEvent.EmailChanged(email)) }, enabled, it)
        }
        NoticedField(signUpNotice(uiState, AccountField.Password, onEvent)) {
            PasswordField(
                input = PasswordInput(uiState.password, isEnabled = enabled, isNew = true),
                onValueChange = { password -> onEvent(SignUpEvent.PasswordChanged(password)) },
                onDone = { onEvent(SignUpEvent.SignUp) },
                modifier = it
            )
        }
        SignUpSubmit(uiState, onEvent)
    }
}

@Composable
private fun SignUpSubmit(uiState: SignUpUiState, onEvent: (SignUpEvent) -> Unit) {
    if (uiState.isSigningUp) {
        LoadingIndicator(text = stringResource(R.string.sign_up_creating))
    } else {
        NoticedField(signUpNotice(uiState, field = null, onEvent)) {
            Button(onClick = { onEvent(SignUpEvent.SignUp) }, modifier = it.fillMaxWidth()) {
                Text(text = stringResource(R.string.sign_up_button))
            }
        }
    }
}

// The message for one place: above a field, or above the button when field is null.
@Composable
private fun signUpNotice(uiState: SignUpUiState, field: AccountField?, onEvent: (SignUpEvent) -> Unit): Notice? {
    val error = uiState.error?.takeIf { it.field == field } ?: return null
    val message = when (error) {
        is SignUpError.InvalidDetails -> R.string.sign_up_invalid
        SignUpError.EmailUsed -> R.string.sign_up_email_used
        SignUpError.Offline -> R.string.sign_up_offline
    }
    return Notice(stringResource(message), uiState.errorId, uiState.isErrorHandled, takesFocus = field != null) {
        onEvent(SignUpEvent.ErrorHandled)
    }
}

@Composable
private fun SignUpPreview(uiState: SignUpUiState) {
    PreviewSurface { SignUpScreen(uiState = uiState, onEvent = {}, onBack = {}) }
}

private fun filledSignUp() = SignUpUiState("Alex Rivera", "alex@example.com", PREVIEW_PASSWORD)

@ThemePreviews
@Composable
private fun SignUpContentPreview() {
    SignUpPreview(SignUpUiState())
}

@ThemePreviews
@Composable
private fun SignUpCreatingPreview() {
    SignUpPreview(filledSignUp().copy(isSigningUp = true))
}

@ThemePreviews
@Composable
private fun SignUpInvalidDetailsPreview() {
    val error = SignUpError.InvalidDetails(AccountField.Name)
    SignUpPreview(SignUpUiState(error = error, errorId = 1, isErrorHandled = true))
}

@ThemePreviews
@Composable
private fun SignUpEmailUsedPreview() {
    SignUpPreview(filledSignUp().copy(error = SignUpError.EmailUsed, errorId = 1, isErrorHandled = true))
}

@ThemePreviews
@Composable
private fun SignUpOfflinePreview() {
    SignUpPreview(filledSignUp().copy(error = SignUpError.Offline, errorId = 1))
}

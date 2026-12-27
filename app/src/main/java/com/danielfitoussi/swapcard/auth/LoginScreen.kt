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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.AccountField
import com.danielfitoussi.swapcard.ui.LoadingIndicator
import com.danielfitoussi.swapcard.ui.Notice
import com.danielfitoussi.swapcard.ui.NoticedField
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEvent: (LoginEvent) -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LoginForm(
            uiState,
            onEvent,
            onCreateAccount,
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

// One column, so the title, fields, messages and buttons scroll together above the keyboard.
@Composable
private fun LoginForm(
    uiState: LoginUiState,
    onEvent: (LoginEvent) -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.screen_login_title), style = MaterialTheme.typography.headlineSmall)
        NoticedField(loginNotice(uiState, AccountField.Email, onEvent)) {
            EmailField(uiState.email, { email -> onEvent(LoginEvent.EmailChanged(email)) }, !uiState.isLoggingIn, it)
        }
        NoticedField(loginNotice(uiState, AccountField.Password, onEvent)) {
            PasswordField(
                input = PasswordInput(uiState.password, isEnabled = !uiState.isLoggingIn, isNew = false),
                onValueChange = { password -> onEvent(LoginEvent.PasswordChanged(password)) },
                onDone = { onEvent(LoginEvent.LogIn) },
                modifier = it
            )
        }
        LoginSubmit(uiState, onEvent)
        // The Logging in state has no such button: this screen is not left while its call runs.
        if (!uiState.isLoggingIn) {
            TextButton(onClick = dropUnlessResumed(block = onCreateAccount)) {
                Text(text = stringResource(R.string.login_create_account))
            }
        }
    }
}

@Composable
private fun LoginSubmit(uiState: LoginUiState, onEvent: (LoginEvent) -> Unit) {
    if (uiState.isLoggingIn) {
        LoadingIndicator(text = stringResource(R.string.login_logging_in))
    } else {
        NoticedField(loginNotice(uiState, field = null, onEvent)) {
            Button(onClick = { onEvent(LoginEvent.LogIn) }, modifier = it.fillMaxWidth()) {
                Text(text = stringResource(R.string.login_button))
            }
        }
    }
}

// The message for one place: above a field, or above the button when field is null.
@Composable
private fun loginNotice(uiState: LoginUiState, field: AccountField?, onEvent: (LoginEvent) -> Unit): Notice? {
    val error = uiState.error?.takeIf { it.field == field } ?: return null
    val message = when (error) {
        is LoginError.EmptyField -> R.string.login_empty_fields
        LoginError.WrongDetails -> R.string.login_wrong_details
        LoginError.Offline -> R.string.login_offline
    }
    return Notice(stringResource(message), uiState.errorId, uiState.isErrorHandled, takesFocus = field != null) {
        onEvent(LoginEvent.ErrorHandled)
    }
}

@Composable
private fun LoginPreview(uiState: LoginUiState) {
    PreviewSurface { LoginScreen(uiState = uiState, onEvent = {}, onCreateAccount = {}) }
}

@ThemePreviews
@Composable
private fun LoginContentPreview() {
    LoginPreview(LoginUiState())
}

@ThemePreviews
@Composable
private fun LoginLoggingInPreview() {
    LoginPreview(LoginUiState("alex@example.com", PREVIEW_PASSWORD, isLoggingIn = true))
}

@ThemePreviews
@Composable
private fun LoginWrongDetailsPreview() {
    LoginPreview(LoginUiState("alex@example.com", PREVIEW_PASSWORD, error = LoginError.WrongDetails, errorId = 1))
}

@ThemePreviews
@Composable
private fun LoginInvalidInputPreview() {
    LoginPreview(LoginUiState(error = LoginError.EmptyField(AccountField.Email), errorId = 1, isErrorHandled = true))
}

@ThemePreviews
@Composable
private fun LoginOfflinePreview() {
    LoginPreview(LoginUiState("alex@example.com", PREVIEW_PASSWORD, error = LoginError.Offline, errorId = 1))
}

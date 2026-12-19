package com.danielfitoussi.swapcard.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PlaceholderAction
import com.danielfitoussi.swapcard.ui.PlaceholderScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun LoginScreen(onEvent: (LoginEvent) -> Unit, modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = R.string.screen_login_title,
        modifier = modifier,
        actions = listOf(
            PlaceholderAction(R.string.temporary_log_in) { onEvent(LoginEvent.LogIn) },
            PlaceholderAction(R.string.temporary_create_account) { onEvent(LoginEvent.CreateAccount) }
        )
    )
}

enum class LoginEvent { LogIn, CreateAccount }

@ThemePreviews
@Composable
private fun LoginScreenPreview() {
    PreviewSurface { LoginScreen(onEvent = {}) }
}

package com.danielfitoussi.swapcard.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PlaceholderAction
import com.danielfitoussi.swapcard.ui.PlaceholderScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun SignUpScreen(onEvent: (SignUpEvent) -> Unit, modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = R.string.screen_sign_up_title,
        modifier = modifier,
        actions = listOf(
            PlaceholderAction(R.string.temporary_log_in) { onEvent(SignUpEvent.LogIn) }
        )
    )
}

enum class SignUpEvent { LogIn }

@ThemePreviews
@Composable
private fun SignUpScreenPreview() {
    PreviewSurface { SignUpScreen(onEvent = {}) }
}

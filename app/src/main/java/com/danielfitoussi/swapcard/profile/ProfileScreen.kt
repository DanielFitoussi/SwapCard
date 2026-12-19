package com.danielfitoussi.swapcard.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PlaceholderAction
import com.danielfitoussi.swapcard.ui.PlaceholderScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun ProfileScreen(onEvent: (ProfileEvent) -> Unit, modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = R.string.screen_profile_title,
        modifier = modifier,
        actions = listOf(
            PlaceholderAction(R.string.temporary_log_out) { onEvent(ProfileEvent.LogOut) }
        )
    )
}

enum class ProfileEvent { LogOut }

@ThemePreviews
@Composable
private fun ProfileScreenPreview() {
    PreviewSurface { ProfileScreen(onEvent = {}) }
}

package com.danielfitoussi.swapcard.pickcard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.PlaceholderAction
import com.danielfitoussi.swapcard.ui.PlaceholderScreen
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

@Composable
fun PickCardScreen(onEvent: (PickCardEvent) -> Unit, modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = R.string.screen_pick_card_title,
        modifier = modifier,
        actions = listOf(
            PlaceholderAction(R.string.temporary_use_this_card) { onEvent(PickCardEvent.UseCard) }
        )
    )
}

enum class PickCardEvent { UseCard }

@ThemePreviews
@Composable
private fun PickCardScreenPreview() {
    PreviewSurface { PickCardScreen(onEvent = {}) }
}

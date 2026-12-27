package com.danielfitoussi.swapcard.ui

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.danielfitoussi.swapcard.ui.theme.SwapCardTheme

// Dynamic color is off in the previews, so that they show our own schemes.
@Composable
fun PreviewSurface(content: @Composable () -> Unit) {
    SwapCardTheme(dynamicColor = false) {
        Surface(content = content)
    }
}

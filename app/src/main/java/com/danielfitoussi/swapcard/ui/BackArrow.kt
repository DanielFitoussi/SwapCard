package com.danielfitoussi.swapcard.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

// The top bar's back arrow. A second tap while the screen leaves does nothing.
@Composable
fun BackArrow(onBack: () -> Unit) {
    IconButton(onClick = dropUnlessResumed(block = onBack)) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = stringResource(R.string.action_back),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@ThemePreviews
@Composable
private fun BackArrowPreview() {
    PreviewSurface { BackArrow(onBack = {}) }
}

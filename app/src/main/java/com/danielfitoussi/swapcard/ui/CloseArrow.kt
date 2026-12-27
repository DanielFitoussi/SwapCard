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

// The top bar's close arrow. A second tap while the screen leaves does nothing.
@Composable
fun CloseArrow(onClose: () -> Unit) {
    IconButton(onClick = dropUnlessResumed(block = onClose)) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.action_close),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@ThemePreviews
@Composable
private fun CloseArrowPreview() {
    PreviewSurface { CloseArrow(onClose = {}) }
}

package com.danielfitoussi.swapcard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing
import kotlinx.coroutines.flow.collectLatest

// Puts the message directly above the content, brings both into view and, if the notice says so, gives it focus.
@Composable
fun NoticedField(notice: Notice?, content: @Composable (Modifier) -> Unit) {
    val focus = remember { FocusRequester() }
    val both = remember { BringIntoViewRequester() }
    val alone = remember { BringIntoViewRequester() }
    var hasFocus by remember { mutableStateOf(false) }
    if (notice != null) {
        // Asked for second, the field wins where the two cannot fit together.
        val bringIntoView: suspend () -> Unit = {
            withFrameNanos { }
            both.bringIntoView()
            alone.bringIntoView()
        }
        LaunchedEffect(notice.errorId) {
            if (!notice.isHandled) {
                withFrameNanos { }
                if (notice.takesFocus) focus.requestFocus()
                // Before the scroll, which a newer one cancels.
                notice.onHandled()
                bringIntoView()
            }
        }
        // The keyboard opens after the focus moved and takes room, so both are brought into view again.
        // Only while it grows: closing it leaves the scroll where the user put it.
        val ime = WindowInsets.ime
        val density = LocalDensity.current
        LaunchedEffect(notice.errorId) {
            var previous = ime.getBottom(density)
            snapshotFlow { ime.getBottom(density) }.collectLatest { height ->
                val grew = height > previous
                previous = height
                if (grew && hasFocus) bringIntoView()
            }
        }
    }
    Column(
        modifier = Modifier.bringIntoViewRequester(both),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
    ) {
        // A new errorId makes a new card, so a screen reader announces a repeated message again.
        if (notice != null) key(notice.errorId) { InlineError(text = notice.message) }
        content(
            Modifier
                .bringIntoViewRequester(alone)
                .focusRequester(focus)
                .onFocusChanged { hasFocus = it.hasFocus }
        )
    }
}

@ThemePreviews
@Composable
private fun NoticedFieldPreview() {
    PreviewSurface {
        NoticedField(Notice(stringResource(R.string.profile_empty_name), errorId = 1, isHandled = true) {}) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                label = { Text(text = stringResource(R.string.profile_name_label)) },
                modifier = it.fillMaxWidth()
            )
        }
    }
}

package com.danielfitoussi.swapcard.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.SessionRepository
import com.danielfitoussi.swapcard.loading.STOP_TIMEOUT_MILLIS
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// For the app's root, not for a screen: the navigation follows this value.
@Inject
class SessionViewModel(session: SessionRepository) : ViewModel() {
    // The first value is the session's own, so a signed-in app never looks signed out for a moment.
    val isSignedIn: StateFlow<Boolean> = session.userId
        .map { it != null }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            session.currentUserId() != null
        )
}

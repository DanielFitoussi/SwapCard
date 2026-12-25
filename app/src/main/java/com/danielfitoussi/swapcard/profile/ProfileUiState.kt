package com.danielfitoussi.swapcard.profile

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object LoadError : ProfileUiState

    // name is what the field shows. Save clears the error, so a form that is saving has none.
    data class Form(val name: String, val isSaving: Boolean = false, val error: SaveError? = null) : ProfileUiState
}

sealed interface SaveError {
    data object EmptyName : SaveError
    data object SaveFailed : SaveError
}

// Only what the ViewModel acts on. The log out move is a navigation lambda until there is sign-in.
sealed interface ProfileEvent {
    data class NameChanged(val name: String) : ProfileEvent
    data object Save : ProfileEvent
    data object Retry : ProfileEvent

    // Forgets what was typed, so it is gone after a log out.
    data object ResetForm : ProfileEvent
}

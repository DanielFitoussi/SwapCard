package com.danielfitoussi.swapcard.auth

import com.danielfitoussi.swapcard.domain.AccountField
import com.danielfitoussi.swapcard.domain.Password

// One form for every state: Content, Creating account, and the three messages.
data class SignUpUiState(
    val name: String = "",
    val email: String = "",
    val password: Password = Password(""),
    val isSigningUp: Boolean = false,
    val error: SignUpError? = null,
    val errorId: Int = 0,
    val isErrorHandled: Boolean = false
)

// field is where the message shows and what takes focus. With none, it shows above the button.
sealed interface SignUpError {
    val field: AccountField? get() = null

    data class InvalidDetails(override val field: AccountField) : SignUpError
    data object EmailUsed : SignUpError {
        override val field = AccountField.Email
    }
    data object Offline : SignUpError
}

sealed interface SignUpEvent {
    data class NameChanged(val name: String) : SignUpEvent
    data class EmailChanged(val email: String) : SignUpEvent
    data class PasswordChanged(val password: Password) : SignUpEvent
    data object SignUp : SignUpEvent
    data object ErrorHandled : SignUpEvent
}

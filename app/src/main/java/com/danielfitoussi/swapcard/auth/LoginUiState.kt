package com.danielfitoussi.swapcard.auth

import com.danielfitoussi.swapcard.domain.AccountField
import com.danielfitoussi.swapcard.domain.Password

// One form for every state: Content, Logging in, and the three messages.
data class LoginUiState(
    val email: String = "",
    val password: Password = Password(""),
    val isLoggingIn: Boolean = false,
    val error: LoginError? = null,
    val errorId: Int = 0,
    val isErrorHandled: Boolean = false
)

// field is where the message shows and what takes focus. With none, it shows above the button.
sealed interface LoginError {
    val field: AccountField? get() = null

    data class EmptyField(override val field: AccountField) : LoginError
    data object WrongDetails : LoginError
    data object Offline : LoginError
}

sealed interface LoginEvent {
    data class EmailChanged(val email: String) : LoginEvent
    data class PasswordChanged(val password: Password) : LoginEvent
    data object LogIn : LoginEvent
    data object ErrorHandled : LoginEvent
}

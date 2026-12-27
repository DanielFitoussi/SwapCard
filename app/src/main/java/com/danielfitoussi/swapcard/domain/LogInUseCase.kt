package com.danielfitoussi.swapcard.domain

import dev.zacsweers.metro.Inject

sealed interface LogInResult {
    data object LoggedIn : LogInResult
    data class EmptyField(val field: AccountField) : LogInResult

    // An unknown email and a wrong password are the same, so neither is revealed.
    data object WrongDetails : LogInResult
}

@Inject
class LogInUseCase(private val session: SessionRepository) {
    // The email is trimmed, the password never is. Throws IOException with no network (C2.3).
    suspend operator fun invoke(email: String, password: Password): LogInResult {
        val address = email.trim()
        return when {
            address.isEmpty() -> LogInResult.EmptyField(AccountField.Email)
            password.value.isEmpty() -> LogInResult.EmptyField(AccountField.Password)
            session.logIn(address, password) -> LogInResult.LoggedIn
            else -> LogInResult.WrongDetails
        }
    }
}

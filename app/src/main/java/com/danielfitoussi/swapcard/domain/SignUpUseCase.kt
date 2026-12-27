package com.danielfitoussi.swapcard.domain

import dev.zacsweers.metro.Inject

private const val MIN_PASSWORD_LENGTH = 6
private val EMAIL = Regex("""[^@\s]+@[^@\s]+\.[^@\s]+""")

sealed interface SignUpResult {
    data object SignedUp : SignUpResult

    // field is the first one that is wrong.
    data class InvalidDetails(val field: AccountField) : SignUpResult
    data object EmailUsed : SignUpResult
}

@Inject
class SignUpUseCase(private val session: SessionRepository) {
    // The name and the email are trimmed, the password never is. Throws IOException with no network.
    suspend operator fun invoke(name: String, email: String, password: Password): SignUpResult {
        val address = email.trim()
        return when {
            name.isBlank() -> SignUpResult.InvalidDetails(AccountField.Name)
            !EMAIL.matches(address) -> SignUpResult.InvalidDetails(AccountField.Email)
            password.value.length < MIN_PASSWORD_LENGTH -> SignUpResult.InvalidDetails(AccountField.Password)
            session.signUp(name.trim(), address, password) -> SignUpResult.SignedUp
            else -> SignUpResult.EmailUsed
        }
    }
}

package com.danielfitoussi.swapcard.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.SignUpResult
import com.danielfitoussi.swapcard.domain.SignUpUseCase
import com.danielfitoussi.swapcard.loading.STOP_TIMEOUT_MILLIS
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

// The typed details live only here: they survive a rotation and are gone after process death.
@Inject
class SignUpViewModel(private val signUp: SignUpUseCase) : ViewModel() {
    private val form = MutableStateFlow(SignUpUiState())

    val uiState: StateFlow<SignUpUiState> = form
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SignUpUiState())

    fun onEvent(event: SignUpEvent) {
        when (event) {
            is SignUpEvent.NameChanged -> form.update { it.copy(name = event.name) }
            is SignUpEvent.EmailChanged -> form.update { it.copy(email = event.email) }
            is SignUpEvent.PasswordChanged -> form.update { it.copy(password = event.password) }
            SignUpEvent.SignUp -> submit()
            SignUpEvent.ErrorHandled -> form.update { it.copy(isErrorHandled = true) }
        }
    }

    private fun submit() {
        val typed = form.value
        if (typed.isSigningUp) return
        form.update { it.copy(isSigningUp = true, error = null) }
        viewModelScope.launch {
            try {
                finish(signUp(typed.name, typed.email, typed.password))
            } catch (expected: IOException) {
                // The state carries the failure to the screen.
                fail(SignUpError.Offline)
            }
        }
    }

    private fun finish(result: SignUpResult) {
        when (result) {
            // The session changed: the app follows it, and this screen is left.
            SignUpResult.SignedUp -> Unit
            is SignUpResult.InvalidDetails -> fail(SignUpError.InvalidDetails(result.field))
            SignUpResult.EmailUsed -> fail(SignUpError.EmailUsed)
        }
    }

    private fun fail(error: SignUpError) {
        form.update {
            it.copy(isSigningUp = false, error = error, errorId = it.errorId + 1, isErrorHandled = false)
        }
    }
}

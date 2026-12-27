package com.danielfitoussi.swapcard.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.LogInResult
import com.danielfitoussi.swapcard.domain.LogInUseCase
import com.danielfitoussi.swapcard.domain.SessionRepository
import com.danielfitoussi.swapcard.loading.STOP_TIMEOUT_MILLIS
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

// The typed details live only here: they survive a rotation and are gone after process death.
@Inject
class LoginViewModel(
    private val logIn: LogInUseCase,
    session: SessionRepository
) : ViewModel() {
    private val form = MutableStateFlow(LoginUiState())
    private var logInJob: Job? = null

    // The cached value is dropped with the subscribers, so an old form cannot show for a frame after a log out.
    val uiState: StateFlow<LoginUiState> = form.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS, replayExpirationMillis = 0),
        LoginUiState()
    )

    init {
        // This screen stays under the logged-in part, so it forgets the form as soon as anyone signs in. A log
        // in still waiting is dropped with it, so its late answer cannot touch the form.
        viewModelScope.launch {
            session.userId.filterNotNull().collect {
                logInJob?.cancel()
                form.value = LoginUiState()
            }
        }
    }

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged -> form.update { it.copy(email = event.email) }
            is LoginEvent.PasswordChanged -> form.update { it.copy(password = event.password) }
            LoginEvent.LogIn -> submit()
            LoginEvent.ErrorHandled -> form.update { it.copy(isErrorHandled = true) }
        }
    }

    private fun submit() {
        val typed = form.value
        if (typed.isLoggingIn) return
        form.update { it.copy(isLoggingIn = true, error = null) }
        logInJob = viewModelScope.launch {
            try {
                finish(logIn(typed.email, typed.password))
            } catch (expected: IOException) {
                // The state carries the failure to the screen (C2.3).
                fail(LoginError.Offline)
            }
        }
    }

    private fun finish(result: LogInResult) {
        when (result) {
            // The session changed: the form is forgotten above, and the app follows the session.
            LogInResult.LoggedIn -> Unit
            is LogInResult.EmptyField -> fail(LoginError.EmptyField(result.field))
            LogInResult.WrongDetails -> fail(LoginError.WrongDetails)
        }
    }

    private fun fail(error: LoginError) {
        form.update {
            it.copy(isLoggingIn = false, error = error, errorId = it.errorId + 1, isErrorHandled = false)
        }
    }
}

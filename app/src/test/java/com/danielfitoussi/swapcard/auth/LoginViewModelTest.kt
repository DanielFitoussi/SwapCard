package com.danielfitoussi.swapcard.auth

import com.danielfitoussi.swapcard.domain.AccountField
import com.danielfitoussi.swapcard.domain.LogInUseCase
import com.danielfitoussi.swapcard.domain.Password
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val session = FakeSessionRepository(signedInAs = null)
    private val password = Password("x".repeat(8))
    private val typed = LoginUiState("sam@example.com", password)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newViewModel() = LoginViewModel(LogInUseCase(session), session)

    // uiState only runs while something collects it.
    private fun TestScope.collect(viewModel: LoginViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private fun TestScope.filledViewModel(email: String = typed.email, secret: Password = password): LoginViewModel {
        val viewModel = newViewModel()
        collect(viewModel)
        viewModel.type(email, secret)
        return viewModel
    }

    private fun LoginViewModel.type(email: String, secret: Password) {
        onEvent(LoginEvent.EmailChanged(email))
        onEvent(LoginEvent.PasswordChanged(secret))
    }

    private fun LoginViewModel.logIn() = onEvent(LoginEvent.LogIn)

    @Test
    fun c2_1_logIn_sendsDetails_thenForgetsThem() = runTest {
        val viewModel = filledViewModel()

        viewModel.logIn()

        assertEquals(listOf(typed.email to password), session.logIns)
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun c2_2_wrongDetails_keepsInput() = runTest {
        session.accepts = false
        val viewModel = filledViewModel()

        viewModel.logIn()

        assertEquals(typed.copy(error = LoginError.WrongDetails, errorId = 1), viewModel.uiState.value)
    }

    @Test
    fun c2_2_emptyEmail_pointsAtEmail() = runTest {
        val viewModel = filledViewModel(email = "")

        viewModel.logIn()

        assertEquals(LoginError.EmptyField(AccountField.Email), viewModel.uiState.value.error)
    }

    @Test
    fun c2_2_emptyPassword_pointsAtPassword() = runTest {
        val viewModel = filledViewModel(secret = Password(""))

        viewModel.logIn()

        assertEquals(LoginError.EmptyField(AccountField.Password), viewModel.uiState.value.error)
    }

    @Test
    fun c2_3_noNetwork_showsOffline() = runTest {
        session.offline = true
        val viewModel = filledViewModel()

        viewModel.logIn()

        assertEquals(typed.copy(error = LoginError.Offline, errorId = 1), viewModel.uiState.value)
    }

    @Test
    fun extra_waiting_showsLoggingIn() = runTest {
        session.accepts = false
        val viewModel = filledViewModel()
        viewModel.logIn()
        session.gate = CompletableDeferred()

        viewModel.logIn()

        assertEquals(typed.copy(isLoggingIn = true, errorId = 1), viewModel.uiState.value)
    }

    @Test
    fun extra_secondTap_callsOnce() = runTest {
        session.gate = CompletableDeferred()
        val viewModel = filledViewModel()
        viewModel.logIn()

        viewModel.logIn()

        assertEquals(1, session.logIns.size)
    }

    @Test
    fun extra_sameErrorTwice_hasNewId() = runTest {
        session.accepts = false
        val viewModel = filledViewModel()
        viewModel.logIn()
        viewModel.onEvent(LoginEvent.ErrorHandled)

        viewModel.logIn()

        assertEquals(typed.copy(error = LoginError.WrongDetails, errorId = 2), viewModel.uiState.value)
    }

    @Test
    fun extra_errorHandled_isRemembered() = runTest {
        session.accepts = false
        val viewModel = filledViewModel()
        viewModel.logIn()

        viewModel.onEvent(LoginEvent.ErrorHandled)

        assertEquals(true, viewModel.uiState.value.isErrorHandled)
    }

    // Sign up is on top of this screen when it signs in.
    @Test
    fun extra_signedInElsewhere_forgetsForm() = runTest {
        val viewModel = filledViewModel()

        session.signUp("Sam", "sam@example.com", password)

        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun extra_signedInElsewhere_oldLogInIsDropped() = runTest {
        val gate = CompletableDeferred<Unit>()
        session.gate = gate
        val viewModel = filledViewModel()
        viewModel.logIn()
        session.gate = null
        session.signUp("Sam", "sam@example.com", password)

        session.accepts = false
        gate.complete(Unit)

        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun extra_signedInWhileHidden_oldFormIsNotShownAgain() = runTest {
        val viewModel = newViewModel()
        val screen = collect(viewModel)
        viewModel.type(typed.email, password)
        screen.cancel()
        advanceTimeBy(6_000)

        session.signUp("Sam", "sam@example.com", password)

        assertEquals(LoginUiState(), viewModel.uiState.value)
    }
}

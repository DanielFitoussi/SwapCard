package com.danielfitoussi.swapcard.auth

import com.danielfitoussi.swapcard.domain.AccountField
import com.danielfitoussi.swapcard.domain.Password
import com.danielfitoussi.swapcard.domain.SignUpUseCase
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import com.danielfitoussi.swapcard.testing.SignUpCall
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SignUpViewModelTest {

    private val session = FakeSessionRepository(signedInAs = null)
    private val password = Password("x".repeat(8))
    private val typed = SignUpUiState("Sam", "sam@example.com", password)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.filledViewModel(form: SignUpUiState = typed): SignUpViewModel {
        val viewModel = SignUpViewModel(SignUpUseCase(session))
        // uiState only runs while something collects it.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        viewModel.onEvent(SignUpEvent.NameChanged(form.name))
        viewModel.onEvent(SignUpEvent.EmailChanged(form.email))
        viewModel.onEvent(SignUpEvent.PasswordChanged(form.password))
        return viewModel
    }

    private fun SignUpViewModel.signUp() = onEvent(SignUpEvent.SignUp)

    @Test
    fun c1_1_signUp_sendsDetails() = runTest {
        val viewModel = filledViewModel()

        viewModel.signUp()

        assertEquals(listOf(SignUpCall("Sam", "sam@example.com", password)), session.signUps)
    }

    @Test
    fun c1_2_invalid_pointsAtTheField() = runTest {
        val wrong = mapOf(
            AccountField.Name to typed.copy(name = ""),
            AccountField.Email to typed.copy(email = "sam"),
            AccountField.Password to typed.copy(password = Password("x".repeat(3)))
        )
        for ((field, form) in wrong) {
            val viewModel = filledViewModel(form)

            viewModel.signUp()

            val expected = form.copy(error = SignUpError.InvalidDetails(field), errorId = 1)
            assertEquals(expected, viewModel.uiState.value)
            assertEquals(field, viewModel.uiState.value.error?.field)
        }
    }

    @Test
    fun c1_3_usedEmail_pointsAtEmail() = runTest {
        session.accepts = false
        val viewModel = filledViewModel()

        viewModel.signUp()

        assertEquals(typed.copy(error = SignUpError.EmailUsed, errorId = 1), viewModel.uiState.value)
        assertEquals(AccountField.Email, viewModel.uiState.value.error?.field)
    }

    @Test
    fun extra_noNetwork_showsOffline() = runTest {
        session.offline = true
        val viewModel = filledViewModel()

        viewModel.signUp()

        assertEquals(typed.copy(error = SignUpError.Offline, errorId = 1), viewModel.uiState.value)
    }

    @Test
    fun extra_waiting_showsCreating() = runTest {
        session.accepts = false
        val viewModel = filledViewModel()
        viewModel.signUp()
        session.gate = CompletableDeferred()

        viewModel.signUp()

        assertEquals(typed.copy(isSigningUp = true, errorId = 1), viewModel.uiState.value)
    }

    @Test
    fun extra_secondTap_callsOnce() = runTest {
        session.gate = CompletableDeferred()
        val viewModel = filledViewModel()
        viewModel.signUp()

        viewModel.signUp()

        assertEquals(1, session.signUps.size)
    }

    @Test
    fun extra_sameErrorTwice_hasNewId() = runTest {
        session.accepts = false
        val viewModel = filledViewModel()
        viewModel.signUp()
        viewModel.onEvent(SignUpEvent.ErrorHandled)

        viewModel.signUp()

        assertEquals(typed.copy(error = SignUpError.EmailUsed, errorId = 2), viewModel.uiState.value)
    }

    @Test
    fun extra_errorHandled_isRemembered() = runTest {
        session.accepts = false
        val viewModel = filledViewModel()
        viewModel.signUp()

        viewModel.onEvent(SignUpEvent.ErrorHandled)

        assertEquals(true, viewModel.uiState.value.isErrorHandled)
    }
}

package com.danielfitoussi.swapcard.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.danielfitoussi.swapcard.auth.LoginScreen
import com.danielfitoussi.swapcard.auth.LoginViewModel
import com.danielfitoussi.swapcard.auth.SignUpScreen
import com.danielfitoussi.swapcard.auth.SignUpViewModel

// The entries of the logged-out part. Logging in and signing up move by themselves: the app follows the session.

@Composable
private fun LoginEntry(newViewModel: () -> LoginViewModel, onCreateAccount: () -> Unit) {
    val loginViewModel = viewModel { newViewModel() }
    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()
    LoginScreen(uiState = uiState, onEvent = loginViewModel::onEvent, onCreateAccount = onCreateAccount)
}

@Composable
private fun SignUpEntry(newViewModel: () -> SignUpViewModel, onBack: () -> Unit) {
    val signUpViewModel = viewModel { newViewModel() }
    val uiState by signUpViewModel.uiState.collectAsStateWithLifecycle()
    SignUpScreen(uiState = uiState, onEvent = signUpViewModel::onEvent, onBack = onBack)
}

internal fun EntryProviderScope<NavKey>.loggedOutEntries(navigator: Navigator, factories: ViewModelFactories) {
    entry<Login> {
        LoginEntry(
            newViewModel = factories.newLoginViewModel,
            onCreateAccount = { navigator.navigate(SignUp) }
        )
    }
    entry<SignUp> {
        SignUpEntry(newViewModel = factories.newSignUpViewModel, onBack = { navigator.goBack() })
    }
}

package com.danielfitoussi.swapcard.testing

import com.danielfitoussi.swapcard.domain.Password
import com.danielfitoussi.swapcard.domain.SessionRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException

const val FAKE_USER_ID = "me"

data class SignUpCall(val name: String, val email: String, val password: Password)

class FakeSessionRepository(signedInAs: String? = FAKE_USER_ID) : SessionRepository {
    private val signedIn = MutableStateFlow(signedInAs)

    override val userId: StateFlow<String?> = signedIn.asStateFlow()

    val logIns = mutableListOf<Pair<String, Password>>()
    val signUps = mutableListOf<SignUpCall>()

    // False: wrong details for a log in, a used email for a sign up.
    var accepts = true
    var offline = false

    // Holds a call until completed, to see what a screen shows while it waits.
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun logIn(email: String, password: Password): Boolean {
        logIns += email to password
        return answer()
    }

    override suspend fun signUp(name: String, email: String, password: Password): Boolean {
        signUps += SignUpCall(name, email, password)
        return answer()
    }

    override fun logOut() {
        signedIn.value = null
    }

    private suspend fun answer(): Boolean {
        gate?.await()
        if (offline) throw IOException("fake failure")
        if (accepts) signedIn.value = FAKE_USER_ID
        return accepts
    }
}

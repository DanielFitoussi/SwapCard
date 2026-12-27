package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.Password
import com.danielfitoussi.swapcard.domain.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

// The seller of the My listings samples, and the account that owns them.
internal const val SAMPLE_USER_ID = "sample-me"
internal const val SAMPLE_EMAIL = "alex@example.com"

// Accounts in memory until there is Firebase Authentication (step 5.1). They are gone when the process dies.
class InMemorySessionRepository(private val names: InMemoryProfileNames) : SessionRepository {
    private class Account(val userId: String, val password: Password?)

    // Temporary, goes away in step 5.1: the sample account takes any non-empty password, so none is written here.
    private val accounts = mutableMapOf(SAMPLE_EMAIL to Account(SAMPLE_USER_ID, password = null))

    private val signedIn = MutableStateFlow<String?>(null)

    override val userId: StateFlow<String?> = signedIn.asStateFlow()

    override suspend fun logIn(email: String, password: Password): Boolean {
        val account = accounts[email.lowercase()] ?: return false
        val matches = account.password?.let { it == password } ?: password.value.isNotEmpty()
        if (matches) signedIn.value = account.userId
        return matches
    }

    override suspend fun signUp(name: String, email: String, password: Password): Boolean {
        val key = email.lowercase()
        if (key in accounts) return false
        val id = UUID.randomUUID().toString()
        accounts[key] = Account(id, password)
        names.store(id, name)
        // Last: whoever sees the new user finds the name.
        signedIn.value = id
        return true
    }

    override fun logOut() {
        signedIn.value = null
    }
}

package com.danielfitoussi.swapcard.domain

import kotlinx.coroutines.flow.StateFlow

// Who is signed in. This is the one truth about it: the navigation follows userId.
interface SessionRepository {
    // The signed-in user's id, or null when nobody is signed in.
    val userId: StateFlow<String?>

    fun currentUserId(): String? = userId.value

    // False when no account has this email and password. Throws IOException with no network.
    // userId changes last, because the caller is cancelled when it changes, and a true result always comes
    // with that change.
    suspend fun logIn(email: String, password: Password): Boolean

    // False when the email is already used. Throws IOException with no network.
    // userId changes last, after the name is stored, because the screen that asked is left when it changes.
    suspend fun signUp(name: String, email: String, password: Password): Boolean

    // Works with no network (C4.3).
    fun logOut()
}

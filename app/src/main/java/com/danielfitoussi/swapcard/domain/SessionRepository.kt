package com.danielfitoussi.swapcard.domain

interface SessionRepository {
    // The id of the signed-in user.
    fun currentUserId(): String
}

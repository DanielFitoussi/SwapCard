package com.danielfitoussi.swapcard.domain

import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    // The signed-in user's profile.
    fun profile(): Flow<Profile>

    // Throws IOException when the name could not be saved; the old name is then kept (C8.3).
    suspend fun saveName(name: String)
}

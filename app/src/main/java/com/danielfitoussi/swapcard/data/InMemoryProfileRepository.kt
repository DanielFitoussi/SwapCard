package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.Profile
import com.danielfitoussi.swapcard.domain.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// A sample profile until Firestore and Room arrive. It lasts only as long as the app process.
class InMemoryProfileRepository : ProfileRepository {
    private val current = MutableStateFlow(Profile(name = "Alex Rivera"))

    override fun profile(): Flow<Profile> = current

    override suspend fun saveName(name: String) {
        current.value = current.value.copy(name = name)
    }
}

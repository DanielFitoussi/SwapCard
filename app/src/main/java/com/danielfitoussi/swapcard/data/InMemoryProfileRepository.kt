package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.Profile
import com.danielfitoussi.swapcard.domain.ProfileRepository
import com.danielfitoussi.swapcard.domain.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// The signed-in user's profile until Firestore and Room arrive. It lasts only as long as the app process.
class InMemoryProfileRepository(
    private val names: InMemoryProfileNames,
    private val session: SessionRepository
) : ProfileRepository {

    override fun profile(): Flow<Profile> = combine(names.byUserId, session.userId) { byUserId, userId ->
        Profile(name = userId?.let(byUserId::get).orEmpty())
    }

    override suspend fun saveName(name: String) {
        session.currentUserId()?.let { names.store(it, name) }
    }
}

package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.data.local.ProfileDao
import com.danielfitoussi.swapcard.data.local.savingToDatabase
import com.danielfitoussi.swapcard.data.local.toProfile
import com.danielfitoussi.swapcard.data.local.withDatabaseFailures
import com.danielfitoussi.swapcard.domain.Profile
import com.danielfitoussi.swapcard.domain.ProfileRepository
import com.danielfitoussi.swapcard.domain.SessionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

// Profiles in Room only. Firestore arrives in stage 5.
class ProfileRepositoryImpl(
    private val dao: ProfileDao,
    private val session: SessionRepository
) : ProfileRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun profile(): Flow<Profile> = session.userId
        .flatMapLatest { userId -> if (userId == null) flowOf(null) else dao.profile(userId) }
        .map { it?.toProfile() ?: Profile(name = "") }
        .withDatabaseFailures()

    override suspend fun saveName(name: String) {
        session.currentUserId()?.let { userId -> savingToDatabase { dao.rename(userId, name) } }
    }
}

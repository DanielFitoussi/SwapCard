package com.danielfitoussi.swapcard.testing

import com.danielfitoussi.swapcard.domain.Profile
import com.danielfitoussi.swapcard.domain.ProfileRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import java.io.IOException

// Answers nothing until a test calls emit or fail. A save succeeds at once unless a test says otherwise.
class FakeProfileRepository : ProfileRepository {
    private val result = MutableStateFlow<Result<Profile>?>(null)
    private var heldSaves: CompletableDeferred<Unit>? = null

    var saveFails = false
    val savedNames = mutableListOf<String>()
    var saveCalls = 0
        private set

    override fun profile(): Flow<Profile> = result.filterNotNull().map { it.getOrThrow() }

    override suspend fun saveName(name: String) {
        saveCalls++
        heldSaves?.await()
        if (saveFails) throw IOException("fake failure")
        savedNames += name
        emit(name)
    }

    fun emit(name: String) {
        result.value = Result.success(Profile(name))
    }

    fun fail() {
        result.value = Result.failure(IOException("fake failure"))
    }

    fun stopAnswering() {
        result.value = null
    }

    // Saves started from now on wait until finishSaves.
    fun holdSaves() {
        heldSaves = CompletableDeferred()
    }

    fun finishSaves() {
        heldSaves?.complete(Unit)
    }
}

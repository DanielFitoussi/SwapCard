package com.danielfitoussi.swapcard.domain

import dev.zacsweers.metro.Inject

@Inject
class SaveProfileUseCase(private val repository: ProfileRepository) {
    // Returns false for a blank name, which is not saved (C8.2).
    suspend operator fun invoke(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        repository.saveName(trimmed)
        return true
    }
}

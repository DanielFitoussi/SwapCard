package com.danielfitoussi.swapcard.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// The name of each account: Sign up writes it, the profile reads it. It lasts only as long as the app process.
@Inject
@SingleIn(AppScope::class)
class InMemoryProfileNames {
    private val names = MutableStateFlow(mapOf(SAMPLE_USER_ID to "Alex Rivera"))

    val byUserId: StateFlow<Map<String, String>> = names.asStateFlow()

    fun store(userId: String, name: String) {
        names.update { it + (userId to name) }
    }
}

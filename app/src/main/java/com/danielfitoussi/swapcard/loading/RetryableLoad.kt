package com.danielfitoussi.swapcard.loading

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import java.io.IOException

/** How long a ViewModel keeps loading after its screen stops collecting (A2). */
const val STOP_TIMEOUT_MILLIS = 5000L

/** A load that [retry] starts again. An [IOException] from [source] becomes [error]. */
class RetryableLoad<T>(
    private val loading: T,
    private val error: T,
    private val source: () -> Flow<T>
) {
    private val retries = MutableStateFlow(0)

    // Set by Retry and used up by the load it starts, so a later restart keeps what is shown.
    private var showLoading = false

    @OptIn(ExperimentalCoroutinesApi::class)
    val states: Flow<T> = retries.flatMapLatest { load() }

    fun retry() {
        showLoading = true
        retries.update { it + 1 }
    }

    private fun load(): Flow<T> = source()
        .onStart {
            if (showLoading) {
                showLoading = false
                emit(loading)
            }
        }
        .catch { cause ->
            if (cause !is IOException) throw cause
            emit(error)
        }
}

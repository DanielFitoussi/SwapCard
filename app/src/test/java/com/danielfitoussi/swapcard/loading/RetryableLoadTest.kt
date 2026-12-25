package com.danielfitoussi.swapcard.loading

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RetryableLoadTest {

    @Test
    fun extra_failureThatIsNotIoException_isThrown() = runTest {
        val failure = IllegalStateException("a bug, not a failed load")
        val load = RetryableLoad(loading = "loading", error = "error") { flow<String> { throw failure } }

        val thrown = runCatching { load.states.first() }.exceptionOrNull()

        assertEquals(failure.message, thrown?.message)
        assertEquals(IllegalStateException::class, thrown?.let { it::class })
    }
}

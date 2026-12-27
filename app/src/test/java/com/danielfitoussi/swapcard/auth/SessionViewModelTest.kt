package com.danielfitoussi.swapcard.auth

import com.danielfitoussi.swapcard.domain.Password
import com.danielfitoussi.swapcard.testing.FakeSessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.collectedViewModel(session: FakeSessionRepository): SessionViewModel {
        val viewModel = SessionViewModel(session)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.isSignedIn.collect {} }
        return viewModel
    }

    // Read before anything collects: only the first value can answer.
    @Test
    fun extra_startsWithRepositoryValue() = runTest {
        val viewModel = SessionViewModel(FakeSessionRepository())

        assertEquals(true, viewModel.isSignedIn.value)
    }

    @Test
    fun c2_1_logIn_isSignedIn() = runTest {
        val session = FakeSessionRepository(signedInAs = null)
        val viewModel = collectedViewModel(session)

        session.logIn("sam@example.com", Password("x".repeat(8)))

        assertEquals(true, viewModel.isSignedIn.value)
    }

    @Test
    fun c4_1_logOut_isSignedOut() = runTest {
        val session = FakeSessionRepository()
        val viewModel = collectedViewModel(session)

        session.logOut()

        assertEquals(false, viewModel.isSignedIn.value)
    }
}

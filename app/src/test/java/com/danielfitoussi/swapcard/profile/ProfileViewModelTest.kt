package com.danielfitoussi.swapcard.profile

import com.danielfitoussi.swapcard.domain.SaveProfileUseCase
import com.danielfitoussi.swapcard.testing.FakeProfileRepository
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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val repository = FakeProfileRepository()
    private val session = FakeSessionRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // uiState only runs while something collects it.
    private fun TestScope.collectedViewModel(): ProfileViewModel {
        val viewModel = ProfileViewModel(repository, SaveProfileUseCase(repository), session)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    private fun TestScope.loadedViewModel(): ProfileViewModel {
        repository.emit("Alex Rivera")
        return collectedViewModel()
    }

    private fun ProfileViewModel.type(name: String) = onEvent(ProfileEvent.NameChanged(name))

    private fun ProfileViewModel.save() = onEvent(ProfileEvent.Save)

    @Test
    fun c9_1_beforeTheProfile_isLoading() = runTest {
        val viewModel = collectedViewModel()

        assertEquals(ProfileUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun c8_1_loadedProfile_showsTheName() = runTest {
        val viewModel = loadedViewModel()

        assertEquals(ProfileUiState.Form("Alex Rivera"), viewModel.uiState.value)
    }

    @Test
    fun c9_2_loadingFails_isLoadError() = runTest {
        val viewModel = collectedViewModel()

        repository.fail()

        assertEquals(ProfileUiState.LoadError, viewModel.uiState.value)
    }

    @Test
    fun c9_2_retry_showsLoadingWhileItWaits() = runTest {
        val viewModel = collectedViewModel()
        repository.fail()
        repository.stopAnswering()

        viewModel.onEvent(ProfileEvent.Retry)

        assertEquals(ProfileUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun c9_2_retry_loadsTheProfileAgain() = runTest {
        val viewModel = collectedViewModel()
        repository.fail()
        repository.emit("Alex Rivera")

        viewModel.onEvent(ProfileEvent.Retry)

        assertEquals(ProfileUiState.Form("Alex Rivera"), viewModel.uiState.value)
    }

    @Test
    fun c8_1_typing_changesTheName() = runTest {
        val viewModel = loadedViewModel()

        viewModel.type("Sam")

        assertEquals(ProfileUiState.Form("Sam"), viewModel.uiState.value)
    }

    @Test
    fun c8_1_whileSaving_isSaving() = runTest {
        val viewModel = loadedViewModel()
        repository.holdSaves()
        viewModel.type("Sam")

        viewModel.save()

        assertEquals(ProfileUiState.Form("Sam", isSaving = true), viewModel.uiState.value)
    }

    @Test
    fun c8_1_heldSaveSucceeds_leavesSavingWithTheNewName() = runTest {
        val viewModel = loadedViewModel()
        repository.holdSaves()
        viewModel.type("Sam")
        viewModel.save()

        repository.finishSaves()

        assertEquals(ProfileUiState.Form("Sam"), viewModel.uiState.value)
    }

    @Test
    fun c8_1_save_showsTheNewName() = runTest {
        val viewModel = loadedViewModel()
        viewModel.type("  Sam  ")

        viewModel.save()

        assertEquals(listOf("Sam"), repository.savedNames)
        assertEquals(ProfileUiState.Form("Sam"), viewModel.uiState.value)
    }

    @Test
    fun c8_2_blankName_isEmptyNameAndOldNameKept() = runTest {
        val viewModel = loadedViewModel()
        viewModel.type("  ")

        viewModel.save()

        assertEquals(ProfileUiState.Form("  ", error = SaveError.EmptyName), viewModel.uiState.value)
        assertEquals(emptyList<String>(), repository.savedNames)
    }

    @Test
    fun c8_2_typingAfterEmptyName_clearsTheMessage() = runTest {
        val viewModel = loadedViewModel()
        viewModel.type("")
        viewModel.save()

        viewModel.type("S")

        assertEquals(ProfileUiState.Form("S"), viewModel.uiState.value)
    }

    @Test
    fun c8_3_saveFails_isSaveFailedAndOldNameKept() = runTest {
        val viewModel = loadedViewModel()
        repository.saveFails = true
        viewModel.type("Sam")

        viewModel.save()

        assertEquals(ProfileUiState.Form("Sam", error = SaveError.SaveFailed), viewModel.uiState.value)
        assertEquals(emptyList<String>(), repository.savedNames)
    }

    // Log out empties the form, so the next user does not see what was typed.
    @Test
    fun c4_1_logOut_signsOutAndForgetsTyped() = runTest {
        val viewModel = loadedViewModel()
        viewModel.type("  ")
        viewModel.save()

        viewModel.onEvent(ProfileEvent.LogOut)

        assertNull(session.currentUserId())
        assertEquals(ProfileUiState.Form("Alex Rivera"), viewModel.uiState.value)
    }

    // With no network a save hangs and then fails; the log out neither waits for it nor shows it.
    @Test
    fun c4_3_logOut_needsNoNetwork() = runTest {
        val viewModel = loadedViewModel()
        repository.holdSaves()
        repository.saveFails = true
        viewModel.type("Sam")
        viewModel.save()

        viewModel.onEvent(ProfileEvent.LogOut)

        assertNull(session.currentUserId())
        repository.finishSaves()
        assertEquals(ProfileUiState.Form("Alex Rivera"), viewModel.uiState.value)
    }

    @Test
    fun extra_saveWhileSaving_isIgnored() = runTest {
        val viewModel = loadedViewModel()
        repository.holdSaves()
        viewModel.save()

        viewModel.save()

        assertEquals(1, repository.saveCalls)
    }

    @Test
    fun extra_typingAfterSaveFailed_keepsTheMessage() = runTest {
        val viewModel = loadedViewModel()
        repository.saveFails = true
        viewModel.save()

        viewModel.type("Sam")

        assertEquals(ProfileUiState.Form("Sam", error = SaveError.SaveFailed), viewModel.uiState.value)
    }
}

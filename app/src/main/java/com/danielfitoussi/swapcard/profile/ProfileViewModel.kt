package com.danielfitoussi.swapcard.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.Profile
import com.danielfitoussi.swapcard.domain.ProfileRepository
import com.danielfitoussi.swapcard.domain.SaveProfileUseCase
import com.danielfitoussi.swapcard.domain.SessionRepository
import com.danielfitoussi.swapcard.loading.RetryableLoad
import com.danielfitoussi.swapcard.loading.STOP_TIMEOUT_MILLIS
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

@Inject
class ProfileViewModel(
    repository: ProfileRepository,
    private val saveProfile: SaveProfileUseCase,
    private val session: SessionRepository
) : ViewModel() {
    // What the user has done to the form. A null name means the field shows the saved name.
    private data class Edit(val name: String? = null, val isSaving: Boolean = false, val error: SaveError? = null)

    private val edit = MutableStateFlow(Edit())
    private val load = RetryableLoad(ProfileUiState.Loading, ProfileUiState.LoadError) {
        repository.profile().map<Profile, ProfileUiState> { ProfileUiState.Form(it.name) }
    }

    private var saveJob: Job? = null

    val uiState: StateFlow<ProfileUiState> = combine(load.states, edit, ::withEdit)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ProfileUiState.Loading)

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.NameChanged -> changeName(event.name)
            ProfileEvent.Save -> save()
            ProfileEvent.LogOut -> logOut()
            ProfileEvent.Retry -> load.retry()
        }
    }

    private fun withEdit(loaded: ProfileUiState, edit: Edit): ProfileUiState =
        if (loaded is ProfileUiState.Form) {
            ProfileUiState.Form(edit.name ?: loaded.name, edit.isSaving, edit.error)
        } else {
            loaded
        }

    // Typing answers Empty name; Save failed stays until the next Save.
    private fun changeName(name: String) {
        edit.update { it.copy(name = name, error = it.error.takeUnless { error -> error == SaveError.EmptyName }) }
    }

    // This ViewModel outlives the log out, so the form is emptied first. A save still running is cancelled,
    // so its result cannot fill the form again. Nothing here needs the network (C4.3).
    private fun logOut() {
        saveJob?.cancel()
        edit.value = Edit()
        session.logOut()
    }

    private fun save() {
        val form = uiState.value as? ProfileUiState.Form ?: return
        if (edit.value.isSaving) return
        edit.value = Edit(name = form.name, isSaving = true)
        saveJob = viewModelScope.launch {
            edit.value = try {
                if (saveProfile(form.name)) Edit() else Edit(form.name, error = SaveError.EmptyName)
            } catch (expected: IOException) {
                // The state carries the failure to the screen (C8.3).
                Edit(form.name, error = SaveError.SaveFailed)
            }
        }
    }
}

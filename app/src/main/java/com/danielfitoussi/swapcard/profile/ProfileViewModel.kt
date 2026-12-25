package com.danielfitoussi.swapcard.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.Profile
import com.danielfitoussi.swapcard.domain.ProfileRepository
import com.danielfitoussi.swapcard.domain.SaveProfileUseCase
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

private const val STOP_TIMEOUT_MILLIS = 5000L

@Inject
class ProfileViewModel(
    private val repository: ProfileRepository,
    private val saveProfile: SaveProfileUseCase
) : ViewModel() {
    // What the user has done to the form. A null name means the field shows the saved name.
    private data class Edit(val name: String? = null, val isSaving: Boolean = false, val error: SaveError? = null)

    private val edit = MutableStateFlow(Edit())
    private val retries = MutableStateFlow(0)

    // Set by Retry and used up by the load it starts, so a later restart keeps what is shown.
    private var showLoading = false

    private var saveJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ProfileUiState> = combine(retries.flatMapLatest { load() }, edit, ::withEdit)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ProfileUiState.Loading)

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.NameChanged -> changeName(event.name)
            ProfileEvent.Save -> save()
            ProfileEvent.ResetForm -> resetForm()
            ProfileEvent.Retry -> {
                showLoading = true
                retries.update { it + 1 }
            }
        }
    }

    private fun load(): Flow<ProfileUiState> = repository.profile()
        .map<Profile, ProfileUiState> { ProfileUiState.Form(it.name) }
        .onStart {
            if (showLoading) {
                showLoading = false
                emit(ProfileUiState.Loading)
            }
        }
        .catch { cause ->
            if (cause !is IOException) throw cause
            emit(ProfileUiState.LoadError)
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

    // A save still running is cancelled, so its result cannot fill the form again.
    private fun resetForm() {
        saveJob?.cancel()
        edit.value = Edit()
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

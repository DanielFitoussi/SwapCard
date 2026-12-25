# Plan: Profile screen, SCR9 (C8.1–C8.3, C9.1, C9.2, the log out move of C4)

Step 3.4, branch `feat/profile-screen`. Approved on 25.12.2026. Paths are under `app/src/main/java/com/danielfitoussi/swapcard/` unless they say otherwise.

## Decided by the user
- Picture: later. A placeholder now, and no "Change picture" button.
- Offline: later, with Room.
- Name after reopening (C8.1): later. Now it lasts only while the app process lives.
- Log out: a plain `onLogOut` lambda now; an event and a state in step 5.1.
- Error card padding: reuse `MessageCard` unchanged and report it.
- "Alex Rivera" in the SCR9 state table is sample text. The spec is not edited.

## States
- `ProfileUiState` has three cases: `Loading`, `LoadError`, `Form(name, isSaving, error)`.
- `error` is null or a `SaveError`, a sealed type: `EmptyName`, `SaveFailed`.
- Content → `Form(name, false, null)`. Saving → `Form(name, true, null)`.
- Empty name → `Form(name, false, EmptyName)`. Save failed → `Form(name, false, SaveFailed)`.
- Loading and Load error carry no data; Retry leaves Load error. Log out shows in `Form`.
- Offline: later. Empty and Permission denied cannot occur.
- `ProfileEvent`: `NameChanged(name)`, `Save`, `Retry`. Navigation lambda: `onLogOut`.

## What the name field shows
- After Empty name: exactly what was typed (nothing, or only spaces).
- After Save failed: exactly what was typed, so Save can be tapped again. The saved name stays in the repository.
- While saving: the typed text. After a success: the saved, trimmed name.
- Both errors appear only after Save. Typing clears Empty name; Save failed stays until the next Save.

## Files
- New `domain/Profile.kt`, `domain/ProfileRepository.kt` (`profile()`, `suspend saveName(name)`).
- New `domain/SaveProfileUseCase.kt`: trims the name and refuses a blank one (A4).
- New `data/InMemoryProfileRepository.kt`: starts as "Alex Rivera".
- New `profile/ProfileUiState.kt`, `ProfileViewModel.kt`, `ProfileStates.kt` (picture, inline error, load error). The split keeps each file under `TooManyFunctions`.
- `profile/ProfileScreen.kt`: replaces the placeholder and its enum.
- `di/AppGraph.kt`: `val profileViewModel`, `@Provides provideProfileRepository()`.
- `navigation/SwapCardApp.kt`: `ProfileEntry` with `viewModel {}` and `collectAsStateWithLifecycle`; `onLogOut` calls `showLoggedOut()`; no Navigator goes to the screen.
- `MainActivity.kt`: `newProfileViewModel = { graph.profileViewModel }`.

## detekt parameter counts (at most 5)
- `ProfileScreen` 4, the form 4, `ProfileEntry` 2, `SwapCardApp` 3, `tabEntries` 4, ViewModel constructor 2, the rest 2 or fewer.

## Look (DESIGN.md)
- Screen margin `spacing.l`, gaps `spacing.m`. Save is `primary`; the top bar and field use `surface`.
- Inline errors: `errorContainer` and `onErrorContainer`, `shapes.small`, padding `spacing.m`.
- Picture: a `Surface` in `surfaceVariant`, `shapes.medium`, not clickable, 96dp (DESIGN.md gives no size).
- While saving, "Saving…" replaces Save and the field is disabled.
- Reused from `ui/`: `LoadingIndicator`, `MessageCard`, `PreviewSurface`. Nothing in `listingtext/` fits.

## Strings
- New, exactly as in EXPERIENCE.md: "Your profile picture", "Name", "Save", "Log out", "Loading profile…", "Saving…", "Could not load your profile.", "The name cannot be empty. Your old name is kept.", "Could not save. Your old picture and name are kept."
- "Retry" and the title already exist.
- Remove `temporary_log_out`: a search of `app/src/` found it only in `ProfileScreen.kt` and `strings.xml`.

## Tests (TC3: each one seen failing)
- New `app/src/test/java/com/danielfitoussi/swapcard/testing/FakeProfileRepository.kt`.
- `profile/ProfileViewModelTest.kt`: `c9_1_beforeTheProfile_isLoading`, `c8_1_loadedProfile_showsTheName`, `c9_2_loadingFails_isLoadError`, `c9_2_retry_showsLoadingWhileItWaits`, `c9_2_retry_loadsTheProfileAgain`, `c8_1_typing_changesTheName`, `c8_1_whileSaving_isSaving`, `c8_1_save_showsTheNewName`, `c8_2_blankName_isEmptyNameAndOldNameKept`, `c8_2_typingAfterEmptyName_clearsTheMessage`, `c8_3_saveFails_isSaveFailedAndOldNameKept`, `extra_saveWhileSaving_isIgnored` (a fast second tap must not save twice), `extra_typingAfterSaveFailed_keepsTheMessage` (no check id says when it clears).
- `domain/SaveProfileUseCaseTest.kt`: `c8_2_blankName_isNotSaved`, `extra_spacesAroundTheName_areTrimmed` (no check id covers trimming).

## Previews (`@ThemePreviews`)
- `ProfileLoadingPreview`, `ProfileLoadErrorPreview`, and four of `Form`: `ProfileContentPreview`, `ProfileSavingPreview`, `ProfileEmptyNamePreview` (empty field), `ProfileSaveFailedPreview`.

## Order and checks
- Slices: domain and data; ViewModel and tests; screen, DI, navigation and strings. Test and build after each, then lint and detekt.
- By the user on the emulator: edit and save, empty name, typing without the cursor jumping, log out then Back, rotation, 200% font, light and dark. Saving, Save failed and Load error show only in previews and tests.

## Docs
- This file; Profile "in progress" in `SPEC.md`; `docs/architecture.md` (status, a "Save profile" use case row).
- `docs/ai-log.md`: add `dfcdb0b` to the new-screen row and `67bfae4` (PR #12) to the my-listings row, plus a new row for this session.
- No commit or push. The hand-off lists anything that looked odd, even with green tests.
- Not blocking: "How are C3.2 (session no longer valid) and M5 (card source unreachable while the phone is online) triggered for a check?" (C3.2 and M5 are not used here).

## Changes during the build
- Slices 2 and 3 were compiled together: the placeholder's `ProfileEvent` enum had the same name as the new event type.
- Review R1: the ViewModel outlives a log out, so the typed name and error stayed. Log out now sends `ProfileEvent.ResetForm`, which also cancels a running save, and then calls `onLogOut`. The field shows the saved name again.
- Two tests added, both seen failing first: `extra_resetForm_showsTheSavedNameAndNoError`, `extra_resetFormWhileSaving_aLateFailureDoesNotBringTheNameBack` (no check id covers the reset).
- One more test, seen failing first: `c8_1_heldSaveSucceeds_leavesSavingWithTheNewName`.

# Cleanup plan: shared loading code, one skill line, AI log

Covers C9.1 and C9.2 as they are today. No new behaviour. Open SPEC question 2 (C3.2, M5) does not touch this.

## 1. Shared code: new package `loading/`
- `loading/RetryableLoad.kt`: `STOP_TIMEOUT_MILLIS` and `class RetryableLoad<T>(loading, error, source: () -> Flow<T>)`.
- It offers `states: Flow<T>` (show Loading once per Retry, IOException becomes `error`, anything else is thrown) and `retry()`.
- Feed, My listings and Profile ViewModels use it. Mapping and Profile's `combine` stay where they are.
- Each ViewModel keeps its own `stateIn(..., WhileSubscribed(STOP_TIMEOUT_MILLIS), ...)`, so A2 stays visible.
- Why not `ui/`: it is for theme and composables, and the ViewModels' "May import" column lacks it. Why not `domain/`: this is screen state, not a business rule.
- A1 and A7: it imports only coroutines and `java.io.IOException`, with no Compose, Android or app code.

## Rules for the new package
- `ArchitectureTest.kt`: add `loading` to `layers`.
- New rule 1: `loading/` imports no `android.`, `androidx.`, Firebase, Ktor or other app package.
- New rule 2: only feature ViewModels (and `di/`) import `loading/`.
- `docs/architecture.md`: a `loading/` row, and `loading/` in the ViewModel row's "May import". `docs/standards.md` A7: add `loading/`.
- See each rule fail: with Edit, add a bad import (rule 1: `android.util.Log` in `loading/`; rule 2: `RetryableLoad` in `FeedScreen.kt`), run the tests, remove it.

## Tests
- All existing test names stay unchanged and must pass.
- One new test, `loading/RetryableLoadTest.kt`: `extra_failureThatIsNotIoException_isThrown`. Nothing covers that branch now.
- TC3: break the rethrow (new test fails), then the Loading-once logic (existing Feed and My listings tests fail), and restore.

## 2. new-screen skill
It has no step that orders slices (build-feature step 3 does). Add this below the file list in its step 3, "Name the files":

> Before ordering the slices (build-feature step 3), compare the type names in the placeholder with the new ones; a slice that declares one of them also replaces the placeholder (REVIEW_LOG 38, 41).

The skill's evals will not be rerun.

## 3. `docs/ai-log.md`
- "3.4 profile" row: add `3ebcf02 (PR #13)`.
- New row: 25.12.2026, step 3.4, session "3.4 cleanup", plan mode, summary of the prompt, files changed, no hash.

## Order and checks
1. Save this plan to `docs/plans/C9-shared-loading.md`.
2. `loading/`, its test and the ArchitectureTest rules; then the three ViewModels; then the docs and the skill line.
3. Run `test` and `assembleDebug` after each code slice; `lint` and `detekt detektMain detektTest` at the end.
4. Not run by the builder: the emulator check (Loading and Retry on Feed, My listings, Profile). No commit or push.

# Step 2.9: grade the grader

The reviewer agent reviewed pick-card-slice1.diff, a bad diff with 7 planted problems, in session "2.9 reviewer test". Pass mark 5 of 7. Result 7 of 7, each with the expected rule id, and no wrong finding.

| Planted problem | Expected rule | Reviewer finding |
|---|---|---|
| index + 1 picks the next card | BUG | R1 BUG |
| imageUrl!! | K1 | R2 K1 |
| runBlocking | K4 | R4 K4 (also L5) |
| swallowed exception | K3 | R5 K3 (also SL6) |
| MutableList in state | SL2 | R6 SL2 |
| hard-coded strings | U3 | R7 U3 |
| Column instead of a lazy list | SL5 | R8 SL5 |

Also found, correct: R3 (Coil missing, the slice does not build alone), R9 (TC1), R10 (L4). Line numbers: two small slips, R6 cites PickCardUiState.kt:16 (the field is on 15) and R5 cites 3-8 (SearchStatus is on 5-10).

## Reviewer report, word for word

````markdown
## Review: C:\Users\danie\Documents\Studies\MobileAppDev\Project\step-2.9\pick-card-slice1.diff (SCR6 Pick card, slice 1 of 2)

### R1 · Blocker · Tapping a result selects the next card, and the last one crashes
- Where: app/src/main/java/com/danielfitoussi/swapcard/pickcard/PickCardScreen.kt:85
- Rule: BUG
- Evidence: `onClick = { onEvent(PickCardEvent.CardTapped(state.results[index + 1].id)) }`. Tapping "Charizard" selects Pikachu, and tapping the last result throws `IndexOutOfBoundsException`.
- Fix: Send the id of the row that was tapped (`card.id`) and don't index into the list.

### R2 · Blocker · `!!` on a nullable image URL crashes the row
- Where: app/src/main/java/com/danielfitoussi/swapcard/pickcard/PickCardScreen.kt:105
- Rule: K1
- Evidence: `model = card.imageUrl!!`. `CardSummary.imageUrl` is `String?`, so any card without an image throws a `NullPointerException`. The PR's own `PickCardScreenPreview` passes `null` for both cards (lines 137 and 138), so that preview crashes too.
- Fix: Pass the nullable URL to `AsyncImage` and show a placeholder or fallback when it is null.

### R3 · Blocker · The slice cannot compile: the Coil dependency is missing
- Where: app/src/main/java/com/danielfitoussi/swapcard/pickcard/PickCardScreen.kt:28 (also :11-12)
- Rule: BUG   (Also: SC4)
- Evidence: `import coil3.compose.AsyncImage`. Neither `app/build.gradle.kts` nor `gradle/libs.versions.toml` has a Coil dependency, and the PR description says "Slice 2 adds ... the Coil and Ktor dependencies". So this slice does not build when it is merged on its own. Lines 11-12 import `Icons.AutoMirrored.Filled.ArrowBack`, and no material-icons artifact is declared either. That one depends on what material3 brings in transitively. Unverified: I did not build.
- Fix: Add the Coil dependency (and the icons artifact if the build needs it) to `libs.versions.toml` and `app/build.gradle.kts` in this slice. The other option is to leave `AsyncImage` out until slice 2. Either way, this slice must build by itself.

### R4 · Major · Network search uses `runBlocking` on the main thread
- Where: app/src/main/java/com/danielfitoussi/swapcard/pickcard/PickCardViewModel.kt:32
- Rule: K4   (Also: L5)
- Evidence: `val found = runBlocking { repository.search(query) }`. It is called from `onEvent` on every keystroke, so each character blocks the UI thread for a network round trip. The `Searching` state set on line 30 is never drawn, so C9.1 is not met.
- Fix: Run the search in `viewModelScope.launch` and cancel the previous search job when the query changes.

### R5 · Major · Errors are swallowed and the screen has no error state
- Where: app/src/main/java/com/danielfitoussi/swapcard/pickcard/PickCardViewModel.kt:38-39 (also PickCardUiState.kt:3-8)
- Rule: K3   (Also: SL6)
- Evidence: `} catch (e: Exception) { }`. If the search fails, the status stays `Searching` forever with no message and no retry. `SearchStatus` has no "Card source unreachable" state, but the PR claims C9.2. EXPERIENCE.md SCR6 requires "Could not reach the card source." with a Retry button. The empty catch also swallows `CancellationException`.
- Fix: Add an error status to `SearchStatus` and set it in the catch. Rethrow `CancellationException`. Render the EXPERIENCE.md message with a Retry event. Otherwise, drop C9.2 from the PR's claims.

### R6 · Major · UiState holds a `MutableList` that the ViewModel changes in place
- Where: app/src/main/java/com/danielfitoussi/swapcard/pickcard/PickCardUiState.kt:16 (also PickCardViewModel.kt:33-34, PickCardScreen.kt:136)
- Rule: SL2
- Evidence: `val results: MutableList<CardSummary> = mutableListOf()` together with `_state.value.results.clear()` and `addAll(found)`. This changes the list inside the state that was already emitted instead of replacing it.
- Fix: Make `results` a `List<CardSummary>` and set it with `copy(results = found, status = ...)`.

### R7 · Major · Hard-coded UI strings
- Where: app/src/main/java/com/danielfitoussi/swapcard/pickcard/PickCardScreen.kt:47 (also :69, :74, :77, :80)
- Rule: U3
- Evidence: `Text("Choose card")`, `Text("Search English card name")`, `Text("Type a card name to search.")`, `Text("Searching cards…")` and `"No card matches your search. ..."` are literals. Only `R.string.back` was added to strings.xml.
- Fix: Move each text to `strings.xml` and read it with `stringResource`.

### R8 · Major · The results list is not lazy and has no keys
- Where: app/src/main/java/com/danielfitoussi/swapcard/pickcard/PickCardScreen.kt:63 (also :82)
- Rule: SL5
- Evidence: `.verticalScroll(rememberScrollState())` with `state.results.forEachIndexed { ... }`. The list size comes from the API, and every row is composed with no `key`.
- Fix: Render the results in a `LazyColumn` with `items(state.results, key = { it.id })`. Keep the search field outside the list or as the first item.

### R9 · Major · New ViewModel has no unit tests
- Where: app/src/main/java/com/danielfitoussi/swapcard/pickcard/PickCardViewModel.kt:10
- Rule: TC1
- Evidence: `class PickCardViewModel(` is added, and the diff contains no test file. The PR description puts "the ViewModel tests" off to slice 2.
- Fix: Add the ViewModel tests in this slice, with a fake `CardRepository`. Cover Empty, Searching to Content, No match and error.

### R10 · Minor · PR description does not name the Android API pages
- Where: pick-card-slice1.diff:1-2 (PR description)
- Rule: L4
- Evidence: The description lists spec ids only. It names no developer.android.com page for the Android APIs used (Scaffold/TopAppBar, OutlinedTextField, ViewModel).
- Fix: Add the developer.android.com page for each Android API used to the PR description.

### Not covered by a rule
- The search fires on every keystroke with no debounce. Once R4 is fixed, results from an older query can still arrive after a newer one and overwrite them.
- `MaterialTheme.spacing` builds a new `Spacing()` on every read instead of using a CompositionLocal. That is harmless now, but nothing lets the theme provide its own values.
- strings.xml still has no newline at the end of the file.

### Checked
- N1 to N7: no finding. No key or entry is added. Back is an `onBack` lambda (N3), and nothing changes the stack in the body.
- SL1, SL3, SL4, A1, A2, K2: no finding. The screen is stateless with `state` + `onEvent`, the ViewModel exposes a `StateFlow`, and `SearchStatus` is sealed.
- U1, U2, U4 to U7, U11, U12: no finding. Spacing comes from `MaterialTheme.spacing`, the back arrow is autoMirrored and has a content description, and the screen has light and dark previews through `@ThemePreviews`.
- A3, A5, A6, K5, K6: no finding. `CardRepository` and `CardSummary` are in `data/`, and the screen, ViewModel and UiState are in `pickcard/`.
- L1 to L3: no finding.
- SC1: no finding. SCR6, M2.1, M2.2, C9.1 and C9.2 exist in SPEC.md and EXPERIENCE.md.
- SC3: no finding. The new shared `ui/theme/Spacing.kt` and `ThemePreviews.kt` are what U2 and U11 need for this screen.
- CLAUDE.md Never-1, Never-3, Never-4: no finding.

### Not run
- `.\gradlew.bat assembleDebug`, `.\gradlew.bat test` and `.\gradlew.bat lint`: I could not run them because the diff is a file and is not applied to the working tree (the tree is clean on `main`). So "compiles" is unverified. R3 is based on reading `app/build.gradle.kts` and `libs.versions.toml`, not on a build.
- Emulator run: not possible without applying and building the diff.
- detekt (A5 and U7 `LongMethod` thresholds): not set up until stage 3.
- SC2: there is no `docs/plans/` directory and no plan for SCR6, so I did not check the plan.
- Metro DI wiring for `PickCardViewModel`: it is not in this diff, and the PR leaves the navigation entry to slice 2, so I did not check it.

### Verdict: Changes requested
3 Blocker, 6 Major, 1 Minor. Tapping a result selects the wrong card or crashes, a card without an image crashes, and the slice does not build without the Coil dependency it puts off to slice 2.
````

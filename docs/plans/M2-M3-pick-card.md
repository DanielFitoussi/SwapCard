# Plan: SCR6 Pick card and version (M2.1–M2.3, M3.1, C9.1, C9.2, T4.1)

Approved on 27.12.2026, with the user's answers and changes in it. M3.2 belongs to SCR5; here "Use this card" only stays disabled without a version.

## Decided by the user

- **Q1:** Version choice shows the card name at once. New EXPERIENCE.md rows for SCR6:
  - Loading versions: the card name, "Version", a spinner with "Loading versions…".
  - Versions unreachable: the card name, "Could not reach the card source.", "Retry".
  - Versions offline: the card name, "No network. Connect to search for cards." No button; Back, then tap the card again.
- **Q2:** images later. The hand-off says the result image and its content description are not met yet.
- **Q3:** Offline and Card source unreachable are both built now. **Q4:** 500 ms after the last change, plus the search key.
- **Q5:** save the text, card id and version, and add SCR6 to SL7 in `docs/standards.md`.
- **Q6:** no shared `LoadError` in this PR; SCR6 uses `MessageCard` directly. The cleanup is a later PR.
- The chosen card goes in its own `ChosenCardStore`, not in `ListingRepository`, which becomes Firestore later.
- In `docs/navigation.md` only the place of the draft changes. SCR6 writes it, SCR5 reads it, and SCR5's ViewModel clears it in `onCleared()` and restores it from its `SavedStateHandle`.

## Design

- **Card source:** `domain/CardRepository` with `InMemoryCardRepository` and sample cards.
  - `suspend fun search(name: String): List<Card>` and `suspend fun variants(cardId: String): CardVariants`; both throw `IOException`.
  - `Card(id, name, setName)`. TCGdex later fills `setName` inside `data/`, so the screen does not change.
- **M3.1:** `CardVariants(normal, holo, reverse)` in `domain/`, with `versions: List<CardVersion>`. This is where the rule lives (A4). TCGdex flags map onto it; firstEdition and wPromo are ignored. The ViewModel accepts only a version in that list.
- **Search:** each change cancels the running job and shows Searching at once, so old results never sit under new text.
  - Blank text is Empty, with no call. A successful empty list is No match. Unchanged trimmed text does not search again.
  - The outcome is kept in the ViewModel, so returning after 5 s in the background does not search again (REVIEW_LOG 36). `RetryableLoad` would re-run it, so it is not reused.
- **SavedStateHandle:** `query`, `cardId`, `version`; no lists. A restore searches again, reopens that card if still found, and reselects the version if still offered. Typing or closing the choice drops the saved card.
- **Result to SCR5:** nothing goes through Navigation 3. `domain/ChosenCardStore` holds it: `val chosenCard: StateFlow<ChosenCard?>`, `fun choose(card: ChosenCard)`, `fun clear()`. `ListingRepository` does not change.
  - The state becomes Used, then the screen calls `onCardUsed`, which runs `navigator.close(PickCard)`.
  - Tested now through `FakeChosenCardStore`, the in-memory store and `NavigatorTest`.
- **App killed between SCR6 and SCR5:** the store is in memory and nothing else keeps the card in this step, so **the choice is lost** and must be picked again. SCR5 is still a placeholder, so nothing visible changes yet.
  - The SCR5 step closes this (decision 0007): its ViewModel collects the store in `viewModelScope`, saves card id and version to `SavedStateHandle`, and refills the store after a restore. It needs a way to fetch a card by id.
  - A kill while SCR6 is still open is covered by SCR6's own saved state.
- **Errors:** a plain `IOException` means Offline, as elsewhere in the app. `CardSourceUnreachableException : IOException` (in `domain/`) means unreachable. The TCGdex code decides which to throw (timeouts, 5xx, bad JSON are unreachable). The fake throws each.
- **detekt:** `SwapCardApp.kt` is split first, with no behaviour change.
  - `ViewModelFactories` (data class of the factory lambdas) replaces the 5 parameters.
  - Entries move to `TabEntries.kt` and `ListingEntries.kt`.

## State table (state → UiState → way out)

- Empty, Searching, Content, No match → `Search(query, Empty | Searching | Found(cards) | NoMatch)` → typing, or tapping a card
- Card source unreachable → `Search(query, Unreachable)` → `Search` event (Retry)
- Offline → `Search(query, Offline)` → `Search` event (keyboard key) or typing
- Version choice → `VersionChoice(card, Offered(versions, chosen))` → `VersionChosen`, `UseCard`, `CloseVersions`
- Loading versions → `VersionChoice(card, Loading)` → the answer, or `CloseVersions`
- Versions unreachable → `VersionChoice(card, Unreachable)` → `RetryVersions`, `CloseVersions`
- Versions offline → `VersionChoice(card, Offline)` → `CloseVersions`, then tap the card again
- Used → `Used` → `onCardUsed`
- Permission denied → cannot occur

**Events:** `QueryChanged`, `Search`, `CardTapped`, `VersionChosen`, `UseCard`, `CloseVersions`, `RetryVersions`.
**Navigation lambdas:** `onBack`, `onCardUsed`. In Version choice, system Back and the top arrow both send `CloseVersions` (`BackHandler`).
**Message position:** search errors sit directly under the search field. A version failure replaces the body from the top. The results keep their scroll position after closing the choice.

## Signatures against detekt (5 parameters, 11 functions)

- `PickCardScreen(uiState, onEvent, onBack, onCardUsed, modifier)`: 5
- `PickCardViewModel(savedState, cards, chosenCards)`: 3; about 10 functions
- `SearchContent(search, listState, onEvent, modifier)`: 4; `VersionChoice(state, onEvent, modifier)`: 3
- `tabEntries(navigator, factories)` and `listingEntries(navigator, factories)`: 2; `PickCardEntry(newViewModel, onBack, onCardUsed)`: 3
- Fakes stay at 11 functions or fewer, by choice and not by rule: detekt's `TooManyFunctions` excludes test folders.

## Files (`app/src/main/java/com/danielfitoussi/swapcard/`)

- New in `domain/`: `Card.kt` (Card, CardVariants, ChosenCard), `CardRepository.kt` (with the exception), `ChosenCardStore.kt`
- New: `data/InMemoryCardRepository.kt`, `data/InMemoryChosenCardStore.kt`
- New in `pickcard/`: `PickCardUiState.kt`, `PickCardViewModel.kt`, `PickCardStates.kt`, `PickCardVersions.kt`; `PickCardScreen.kt` replaced
- New: `ui/BackArrow.kt` (moved out of `ListingDetailsScreen.kt`)
- New in `navigation/`: `ViewModelFactories.kt`, `TabEntries.kt`, `ListingEntries.kt`; `SwapCardApp.kt` and `MainActivity.kt` changed
- Changed: `di/AppGraph.kt`, `res/values/strings.xml`
- Reused: `CardVersion` and its `label`, `MessageCard`, `LoadingIndicator`, `STOP_TIMEOUT_MILLIS`

## Wiring

- `AppGraph`: accessor `pickCardViewModelFactory: PickCardViewModel.Factory`, `@Provides provideCardRepository()`, and `@Provides @SingleIn(AppScope::class) provideChosenCardStore()`.
- Entry: `viewModel { newViewModel(createSavedStateHandle()) }`, `collectAsStateWithLifecycle`, no Navigator passed to the screen.
- `MainActivity`: `newPickCardViewModel = { saved -> graph.pickCardViewModelFactory.create(saved) }` inside `ViewModelFactories`.

## Strings (exact EXPERIENCE text)

- `pick_card_search_hint` "Search English card name"; `pick_card_prompt` "Type a card name to search."
- `pick_card_searching` "Searching cards…"; `pick_card_no_match` "No card matches your search. You can only pick a card from the card source."
- `pick_card_unreachable` "Could not reach the card source."; `pick_card_offline` "No network. Connect to search for cards."
- `pick_card_version_heading` "Version"; `pick_card_use` "Use this card"; `pick_card_loading_versions` "Loading versions…"
- Reused: `screen_pick_card_title`, `action_retry`, `action_back`, `version_*`
- Removed: `temporary_use_this_card` (searched `app/src/`: only the placeholder uses it)

## Tests (all TC3: broken in the ViewModel or owning class, seen red, restored, `cmp`)

Only the files broken for TC3 are copied to the scratchpad. `local.properties` is never copied or read.

- `pickcard/PickCardViewModelTest.kt`, with `testing/FakeCardRepository.kt` (records arguments, has gates) and `testing/FakeChosenCardStore.kt` (records `choose`):
  - `m2_1_search_showsCards`, `m2_1_useCard_writesCardAndVersionToStore`, `m2_2_noResults_showsNoMatch`, `extra_useCardWithoutACard_writesNothing`
  - `m3_1_cardWithoutHolo_offersNoHolo`, `m3_1_versionNotOffered_isIgnored`
  - `c9_1_typing_showsSearchingUntilAnswer`, `c9_1_tappedCard_showsLoadingVersions`
  - `c9_2_unreachable_showsUnreachable`, `c9_2_retry_showsSearchingThenCards`, `c9_2_versionsUnreachable_showsFailure`, `c9_2_retryVersions_showsLoadingThenVersions`
  - `extra_offline_showsOffline`, `extra_versionsOffline_showsOffline`, `extra_blankText_showsEmpty_noSearch`, `extra_search_waitsForPause`, `extra_searchKey_searchesAtOnce`
  - `extra_newerSearch_ignoresOlderAnswer`, `extra_sameText_noSecondSearch`, `extra_returningAfterStop_keepsResults`
  - `extra_closeVersions_returnsToResults`, `extra_lateVersionsAfterClose_areIgnored`, `extra_useWithoutVersion_writesNothing`
  - `extra_restore_showsCardAndVersion`, `extra_restore_cardGone_showsResults`, `extra_restore_versionNoLongerOffered_isNotChosen`, `extra_restore_afterClose_showsResults`
  - `extra_restore_searchFails_thenRetry_reopensCardAndVersion`, `extra_restore_typingOtherText_doesNotOpenCard`, `extra_restore_sameTextAgain_stillOpensCard`
  - `extra_restore_noMatch_forgetsCard`, `extra_restore_versionsFail_thenRetry_keepsVersion`, `extra_clearingTextWhileSearching_staysEmpty`
- M2.3 (no way to type in a card) is a manual check: no unit test covers it.
- `domain/CardVariantsTest.kt`: `m3_1_noHolo_isNotOffered`, `m3_1_noNormal_isNotOffered`, `m3_1_allVariants_offeredInOrder`
- `data/InMemoryCardRepositoryTest.kt`: `extra_search_matchesPartOfNameIgnoringCase`, `m3_1_samplePikachu_hasNoHolo`
- `data/InMemoryChosenCardStoreTest.kt`: `m2_1_choose_isReadBack`, `extra_clear_removesTheCard`
- `navigation/NavigatorTest.kt`: `extra_useCard_closesPickCard`
- The `extra_` tests cover states and timing that have no check id.

## Previews (`@ThemePreviews`)

`PickCardEmptyPreview`, `SearchingPreview`, `ResultsPreview`, `NoMatchPreview`, `UnreachablePreview`, `OfflinePreview`, `VersionsLoadingPreview`, `VersionChoicePreview`, `VersionsUnreachablePreview`, `VersionsOfflinePreview`, `UsedPreview` (each prefixed `PickCard`)

## Slices (each: test, assembleDebug, detekt detektMain detektTest)

1. Split `SwapCardApp.kt`; add 224c57c (PR #18) to the "3.4 skill-lessons-2" row in `docs/ai-log.md`
2. `domain/`, `data/`, fakes and their tests
3. ViewModel, UiState, screen, shared `ui/` pieces and strings together (the placeholder's `PickCardEvent` name clashes, REVIEW_LOG 38)
4. Graph, entry, `NavigatorTest`, previews, docs; then lint

## After review

The first review (27.12.2026) asked for changes, with one Major.

- **R1 (REVIEW_LOG 55):** the Searching state scrolls like the No match text, with the spinner centred when there is room. Card source unreachable and Offline use `MessageCardBody` inside the list, so they scroll with it.
- **Announcements:** the live region on "Loading versions…" is removed, so SCR6 behaves like the other screens. Q1's text stays, but a screen reader does not announce it by itself. Announcing loading and errors in the whole app is a separate later task.
- **Tests:** the restore, clear-while-searching and `normal = false` tests above were added, `extra_restore_cardGone_showsResults` now also proves the card is forgotten, and `m2_3_useCardWithoutACard_writesNothing` was renamed to `extra_`.
- **Not tested:** `VersionChosen` while versions load: the screen offers no way to do it. A second `loadVersions` while one runs has no test either; two fast taps could start one, and `versionsJob?.cancel()` handles it.
- **The field squashed (REVIEW_LOG 56):** found on the emulator. The field and what is under it are now one `LazyColumn`, and Version choice scrolls as a whole, so the card name and the heading move with the options. `ui/MessageCard` gained `MessageCardBody`, the card without its own scrolling, used by the two SCR6 error cards. No unit test can see this layout, so it stays an emulator check.
- **Also changed:** the No match and prompt texts scroll, the keyboard's search key hides the keyboard, and decision 0007 names SCR6.
- **Keyboard over the results:** found on the emulator. A drag of the list by the user clears the focus, which hides the keyboard; a scroll by the app does not. No unit test can see this, so it stays an emulator check.

## Docs and checks by the user

- Docs: SPEC.md "Create listing" becomes in progress; EXPERIENCE.md rows (Q1); `docs/standards.md` SL7 (Q5); `docs/navigation.md` and `docs/architecture.md` for `ChosenCardStore`; the ai-log row for this step; a REVIEW_LOG entry (asked for by the user).
- Emulator: M2.2, M2.3, M3.1, the spinners, Back and the arrow in Version choice, "Use this card" returning to SCR5, restore after process death, 200% font, TalkBack on the Version group.

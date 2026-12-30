# Plan: Pick card's version choice as a bottom sheet (SCR6; M2.1, M3.1, C9.1, C9.2)

Approved on 30.12.2026, with the user's answers in it. One PR on `feat/version-sheet`. The user commits and pushes.

## Decided by the user
1. **State, not a destination** (section 1).
2. **A new check in `ArchitectureTest`:** no app file imports `BackHandler` or `PredictiveBackHandler`. It keeps the rule after this step.
3. **Two extra docs change:** `docs/back-button-test.md` (rows 11 and 12) and rule N7 in the review-code checklist, which still mentions the exception.

## 1. State or destination
- **The lecture's test:** back stack: no need. Link: no, the app has no deep links. Restore after process death: yes (SL7). Read strictly, that one yes points to a **destination**.
- **Why state was still recommended:** the restore already works through `SavedStateHandle` and is tested, so a key would add no behaviour. It would add a failure: a key carries only an id, so the sheet would ask TCGdex again for the card's name, set and image.
- **State changes:** nothing in `navigation/`. In `docs/navigation.md`: section 1 stays, moves 16 and 33 and the SCR6 Back row mention the sheet, the `BackHandler` exception goes, section 5 says sheets are state like dialogs.
- **Destination would have changed:** a `PickVersion(cardId)` key, `BottomSheetSceneStrategy` copied from the recipe (92 lines), `sceneStrategies` in `SwapCardApp`, a second ViewModel with its factory and tests, and "Use this card" popping two entries. In `docs/navigation.md`: sections 1 to 5.
- **Who answers Back:** in Material 3 1.4.0 (source read), `ModalBottomSheet` opens its own window and handles Back there, in both options. So with the sheet open, the sheet answers; with it closed, `NavDisplay` alone does. They never compete for one gesture, and our code has no handler.

## 2. Dependencies
None. `ModalBottomSheet` is in the Material 3 we have; it needs the same experimental opt-in as our `TopAppBar`.

## 3. What happens, and what shows it
- **Back, swipe down, tap outside, tap on the drag handle:** the sheet slides away, then sends `CloseVersions`; the same results stay at the same scroll position. The top arrow is under the scrim, so a tap there also only closes the sheet.
- **Closing forgets the chosen version**, as today. It is kept through rotation, Retry and a restore.
- **Rotation:** the ViewModel survives, so the sheet, card and version stay.
- **Process death:** the search runs again, then the sheet reopens over the results with its version.
- **ViewModel tests:** close: `extra_closeVersions_returnsToResults`, `extra_lateVersionsAfterClose_areIgnored`. Retry: `c9_2_retryVersions_showsLoadingThenVersions`. Restore: the `extra_restore_...` tests in both test classes.
- **No unit test shows the gestures or a real rotation:** Compose UI tests are not set up for `test`. Those are emulator checks.

## 4. Files (`pickcard/` unless named)
- `PickCardUiState.kt`: `VersionChoice` becomes a nullable `choice` inside `Search`, so results and sheet show together. A2, SL2.
- `PickCardViewModel.kt`: only `toUiState()` and the type name change; saving and restoring stay. A2, SL7.
- `PickCardScreen.kt`: `BackHandler` removed, the arrow always calls `onBack`, the sheet shows while `choice` is set. SL1.
- `PickCardVersions.kt`: new `VersionSheet` around `VersionContent`, with `skipPartiallyExpanded = true`; otherwise a tall sheet needs two Backs and may hide the button. Previews draw the content on a sheet-coloured surface. U1, U2, U11.
- `PickCardStates.kt` (the approved plan named `PickCardResults.kt` by mistake): clears the search field's focus when the sheet opens, so the keyboard does not return on close. SL4.
- **Docs:** `EXPERIENCE.md` SCR6 (component, the four version states "in a sheet over the results", how it closes); `wireframes.html` (those four states drawn as a sheet); `navigation.md` (section 1); `architecture.md` (one phrase in Status; layers and graph stay); `back-button-test.md` and the review-code checklist (decision 3).
- `docs/ai-log.md`: `2ce289f (PR #34)` on the "4.4 card-images" row, and a new row "4.4 version-sheet".

## 5. Tests (TC3)
- **Adapted:** `PickCardViewModelTest` assertions on `VersionChoice` now also expect the results under it, and its `results()` helper also checks that no sheet is open. No tests are added there: the class is near detekt's LargeClass limit.
- **New `PickCardSheetTest.kt`:** `extra_loadMoreUnderSheet_keepsChoice` (the list is now alive under the sheet) and `extra_returningAfterStop_keepsSheet`.
- **`ArchitectureTest`:** the `BackHandler` check.
- **Each round, one step at a time:** break, confirm it, run, restore, `cmp`. Breaks: results dropped while a choice is open; loading more clears the choice; close keeps the choice; the choice lost on a new collector; the `BackHandler` import put back; the `PredictiveBackHandler` import added (a sixth round, added while building).

## 6. Slices
1. The `pickcard/` code and its tests together, since the state change does not compile without the screen.
2. The `ArchitectureTest` check, then the TC3 rounds.
3. Docs, then lint and the reviewer agent.
- After each: `test`, `assembleDebug`, all detekt tasks. `PickCardVersions.kt` ends at 9 functions; `PickCardStates.kt` gains none.
- **Running work:** closing cancels the versions request, as today; loading more goes on under the sheet.

## 7. On the emulator (gesture navigation on: Settings, System, Navigation mode)
1. New listing, Choose card, search "Pika", scroll, tap a card: the sheet rises over the dimmed results with name, versions and a disabled "Use this card".
2. Close it four ways: Back, swipe down, tap outside, tap the handle. Each time: the same results, same scroll position, no keyboard.
3. **Predictive back, sheet open:** drag slowly from the edge and hold: the sheet shrinks a little and New listing does not show. Slide back: it stays. Let go past the threshold: only the sheet closes.
4. **Predictive back, sheet closed:** the same drag previews New listing behind Pick card; letting go returns there.
5. Choose Reverse, rotate twice: the sheet and Reverse stay, and in landscape "Use this card" can be reached by scrolling.
6. Use this card: New listing shows the card and version; Back goes to Listings, never to Pick card.
7. Airplane mode, tap a result: the offline message in the sheet; Back returns to the results. Retry needs an unreachable source, which we cannot trigger (SPEC question 2), so unit tests only.
8. **Restore:** real process death lands on Login until step 5.1, so it cannot be seen. Possible substitute: Developer options, "Don't keep activities", open the sheet, Home, return: it should reopen with its version. This trigger was not tried when the plan was written; turn it off afterwards.
9. Dark theme and 200% font: nothing cut off. Then rerun `docs/back-button-test.md`.

### Results
Run by Daniel on 30.12.2026, on the emulator (Medium Phone, API 37): all 9 checks passed.
- Check 7: the offline message and Back. Retry for the versions still rests on unit tests.
- Check 8: with "Don't keep activities" on, the sheet reopened with its version. This closes the activity but does not kill the process, so a real process death stays unseen until step 5.1.
- Checks 2 and 6 also cover rows 11, 12 and 13 of `docs/back-button-test.md`; row 12 was run with its second tap on the arrow. Only these three rows were rerun, not the whole test.

## Changed while building
- **Review finding R1 (Minor):** the list state moved from `PickCardScreen` into `SearchContent`. It was kept outside only because the version choice used to replace the results.
- `docs/back-button-test.md`: row 13 is also marked "to run", because "Use this card" is now in the sheet.

## Not in this step
Screenshots, any other screen, a Close button in the sheet (no text for one in `EXPERIENCE.md`).

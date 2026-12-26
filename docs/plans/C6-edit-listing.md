# Plan: Edit listing (SCR8): C6.1 (text only), C6.2, C6.3, S2.2, S2.3, C9.1, C9.2; C6.4 already covered

## Your decisions
- Change photo is deferred, with no button. **The photo part of C6.1 stays unmet**; the hand-off says so.
- Offline is built: an `IOException` from the save shows the Offline state. Save failed has no cause until Firestore can refuse a save; its string and preview are kept.
- SCR8 loads by `listingId`, with Loading and Load error, and EXPERIENCE.md changes as under Docs.
- The close arrow's content description is "Close".

## States (state → `EditListingUiState` → way out)
- Loading → `Loading` → listing arrives or fails. Load error → `LoadError` → `Retry`.
- Content, Incomplete, Invalid price, Offline, Save failed → `Form(listing, fields, error)` → edit or `Save`.
- Saving → `Form(isSaving = true)`, drawn as "Saving…" with the spinner.
- Sold meanwhile → `Sold`; Deleted meanwhile → `Gone` → "Back to my listings".
- Success → `Saved` → the screen leaves (A3). Empty and Permission denied cannot occur.
- Events: `Retry`, `ConditionChanged`, `PriceChanged`, `DescriptionChanged`, `ContactChanged`, `OpenToTradeChanged`, `Save`.
- Navigation lambdas: `onClose`, `onSaved`, `onBackToMyListings`.

## Decisions
- **Loading and "meanwhile":** reuse `ViewListingUseCase` and `RetryableLoad`. Null means `Gone`; no Edit action and sold means `Sold`; another user's listing shows `Gone`.
- **Filled once:** the ViewModel keeps the listing from the first Content and builds the form from it. A later emission can only switch the screen to `Sold` or `Gone`; a later load failure leaves the form. So Save also writes the untouched fields as they were when the screen opened.
- **Refused Save:** the result sets `Sold` or `Gone` itself, without waiting for the flow.
- **Use case:** `EditListingUseCase` returns `Saved`, `NotFound`, `NotOwner`, `Sold`, `Incomplete` or `InvalidPrice`, checked in that order; `IOException` passes through.
- **Field rules, written once:** `checkListingFields(fields)` in `domain/`: any blank field first, then the price. `PublishListingUseCase` will call it too; `condition` is nullable for that.
- **Price:** text in the form, `Long` cents in domain. Accept digits with up to 2 decimals after a dot or a comma (`12`, `12.5`, `12,50`), at most 7 whole digits. Blank is Incomplete. `0`, `-5`, `abc`, `$5`, `1,234.50`, `1.234,50`, `1.234` are Invalid price. No grouping.
- **Prefill:** `formatPriceInput(cents)` uses `Locale.US` with no grouping, so it is always `120.00`, which the parser accepts.
- **SL7:** `SavedStateHandle` holds condition (enum name), price, description, contact and switch, each only once the user changes it. No photo or listing.
- **Metro:** two `@Assisted` parameters (`listingId`, `SavedStateHandle`); the entry calls `viewModel { newViewModel(createSavedStateHandle()) }`. No new dependency: `lifecycle-viewmodel-savedstate` is already on the classpath transitively.
- **After Save:** pop to the opener (SCR4 or SCR7), as navigation.md row 25 says. Both collect the repository flow. New `Navigator.close(key)` pops only if that key is on top, so a save finishing as the screen closes cannot pop twice.
- Errors stay until the next Save.

## Back during Saving (goes in the hand-off)
- Back is allowed. The screen is popped, the ViewModel is cleared and `viewModelScope` cancels the save. No message is shown.
- Cancelled before the write, nothing is saved. With the in-memory repository the write does not suspend, so it has finished before Back can be pressed.
- With Firestore later, cancelling the wait may not stop the transaction: the server could take the change while the Room update (DA2) is skipped. That has to be settled when the Firestore repository is built.

## Files (under `app/src/main/java/com/danielfitoussi/swapcard/` unless said)
- New: `domain/ListingFields.kt` (`ListingFields`, `ListingChanges`, rules, price parsing and prefill), `domain/EditListingUseCase.kt`.
- Change: `domain/ListingRepository.kt`, `data/InMemoryListingRepository.kt` (`update(id, changes)`).
- New: `editlisting/EditListingUiState.kt`, `EditListingViewModel.kt`, `EditListingStates.kt` (form). Replace `EditListingScreen.kt`.
- Move to `ui/` for reuse: `InlineError` (from profile) to `ui/InlineError.kt`; listing load error and unavailable message to `ui/ListingMessages.kt`, with text parameters. Change `ProfileStates.kt`, `ProfileScreen.kt`, `ListingDetailsStates.kt`, `ListingDetailsScreen.kt`.
- Change: `di/AppGraph.kt` (accessor `editListingViewModelFactory`, no new `@Provides`), `MainActivity.kt` (`newEditListingViewModel = { id, saved -> ...create(id, saved) }`).
- Change: `navigation/SwapCardApp.kt` (`EditListingEntry` with `viewModel {}`, `collectAsStateWithLifecycle`, no Navigator passed), `navigation/Navigator.kt`.
- New `app/src/main/res/drawable/ic_close.xml`. Change `app/src/main/res/values/strings.xml`.
- Test files: those under Tests, plus `testing/FakeListingRepository.kt`.
- DESIGN.md: margin `l`, gaps `m`, errors `errorContainer`/small shape, message cards `surfaceContainerLow`, menu `surfaceContainer`, switch track `surfaceContainerHighest`. Tags and read-only text are not clickable.

## New strings (exact text)
- From SCR8: "The card and version cannot be changed."
- "Condition" / "Price (USD)" / "Description" / "Contact details"
- "Some fields are empty. Fill in every field to save. The old listing stays."
- "Enter a price above zero. The old listing stays."
- "No network. Nothing was saved. Buyers still see the old listing."
- "Could not save. The old listing stays."
- "This listing is sold" / "A sold listing cannot be edited." / "Back to my listings"
- "Close" (added to EXPERIENCE.md)
- "%1$s · %2$s · %3$s" (the layout of SCR8's "Charizard · Base Set · Holo")
- Reused: "Edit listing", "Open to trade", "Loading listing…", "Could not load this listing.", "Retry", "This listing is no longer available", the condition names.
- Renamed: `profile_save` "Save" and `profile_saving` "Saving…" to `action_save`, `action_saving`.
- Removed: `placeholder_listing_id` (only the placeholder uses it). No `temporary_` string goes.

## detekt limits
- Parameters: ViewModel 4, factory 2, use case 2, screen 4, `update` 2.
- At the limit: `SwapCardApp` 5 parameters; `SwapCardApp.kt` 11 functions. The next screen needs a split.
- `FakeListingRepository` would reach 12 functions: merge `stopAnsweringMine` into `stopAnswering` (changes `MyListingsViewModelTest.kt`).

## Slices (test, assembleDebug and detekt after each)
1. Domain, repository, fake. 2. ViewModel and UiState. 3. Move shared composables to `ui/`. 4. Screen (replaces the placeholder, same name), graph, navigation, strings.

## Tests (TC3: each seen failing; ViewModel tests by breaking the ViewModel)
- `EditListingUseCaseTest`: `c6_1_validEdit_isSaved`, `c6_3_blankField_isIncomplete`, `extra_missingListing_isNotFound`, `c6_4_otherUser_isNotOwner`, `extra_soldListing_isRefused`, `extra_checkOrder_ownerBeforeFields`.
- `ListingFieldsTest`: `c6_3_emptyComesBeforePrice`, `extra_priceText_parsesToCents`, `extra_badPrice_isInvalid`, `extra_prefill_ignoresPhoneLanguage`, `extra_prefill_isAcceptedByParser`.
- `EditListingViewModelTest`: `c9_1_beforeAnswer_isLoading`, `c9_2_failure_thenRetry_loads`, `c6_1_form_isFilledFromListing`, `s2_2_switchOff_isSaved`, `c6_1_save_showsSavingThenSaved` (gate), `c6_3_incomplete_keepsInput`, `extra_invalidPrice_showsError`, `c6_2_offlineSave_showsOffline_keepsInput`, `s2_3_offlineSwitch_isNotSaved`, `extra_secondSave_isIgnored`, `extra_listingEmitsAgain_keepsTypedPrice`, `extra_laterLoadFailure_keepsForm`, `extra_soldWhileOpen_showsSold`, `extra_deletedWhileOpen_showsGone`, `extra_refusedSave_showsSoldOrGone`, `extra_typedInput_survivesNewViewModel`.
- `InMemoryListingRepositoryTest`: `c6_1_update_reachesDetailsAndBothLists`.
- `ListingDetailsViewModelTest`, `MyListingsViewModelTest`: `c6_1_editedListing_showsNewValues`.
- `NavigatorTest`: `c6_1_closeEdit_fromDetails_showsDetails`, `c6_1_closeEdit_fromMyListings_showsMyListings`, `extra_closeEditTwice_popsOnce`.
- Previews (`@ThemePreviews`): `EditListing` + `Loading`, `LoadError`, `Content`, `Saving`, `Incomplete`, `InvalidPrice`, `Offline`, `SaveFailed`, `Sold`, `Gone`, `Saved` + `Preview`; one each for the moved `ui/` composables.

## You check on the emulator
- Edit from SCR7 and from SCR4, wait more than 5 s before saving, then see the new values and press Back. Watch for one frame of the old values.
- Type, background the app, `adb shell am kill com.danielfitoussi.swapcard`, reopen: the input is still there.
- With the phone set to a comma language, the price shows `120.00`; see whether the decimal keyboard offers a dot.
- Light, dark, 200% font.
- Not possible on the emulator yet (unit tests only): Offline, because the in-memory repository never throws; Sold and Deleted meanwhile, which need a second device.

## Docs
- EXPERIENCE.md: add C9 to SCR8's "Serves" and to the traceability rows; SCR8 components (spinner for load too); Loading row rewritten; new Load error row; "Save returns to SCR7" and Saving's "Success goes to SCR7" become "the screen that opened SCR8"; UC4 steps 2 and 3 to match; "Close" note. `wireframes.html` stays unchanged.
- `architecture.md` status text; new `docs/plans/C6-edit-listing.md`; new `ai-log.md` row.
- `ai-log.md`: add `9389c58 (PR #16)` to the "3.4 skill-lessons" row.
- Not met after this: the photo part of C6.1, every two-phone check, and the phone check of C6.2 and S2.3. No commit or push.

## After review
Added on 26.12.2026, after the reviewer agent's report. Each new or changed test was seen failing with its logic broken, one break at a time.
- `extra_refusedSave_showsSoldOrGone` is split into `extra_refusedSave_soldShowsSold` and `extra_refusedSave_deletedShowsGone`: the loop stopped at the sold case, so the deleted one was never seen failing.
- `extra_otherUsersListing_showsGone` and `extra_refusedSave_notOwnerShowsGone` (`EditListingViewModelTest`): another user's listing showed Gone with no test.
- `FakeListingRepository` records the ids of `listing(id)` and `update(id, changes)`. `c6_1_form_isFilledFromListing` and `c6_1_save_showsSavingThenSaved` assert "1", and `c6_1_validEdit_isSaved` edits "7".
- `c6_1_save_showsSavingThenSaved` also asserts the changes sent: the typed price, and every other field as first filled.
- `c9_2_failure_thenRetry_loads` also asserts Loading while Retry waits.
- A comma is accepted as the decimal separator, because some keyboards offer only a comma. The prefill stays `120.00`.
- A missing comma on line 3 of `docs/architecture.md`.

Added on 26.12.2026, after the recheck.
- R1: a refused save left its message above the visible part of the form. `Form.errorId` goes up with each failed save, and the form scrolls to the top when it changes. The message stays where it was.
- `c6_3_sameErrorTwice_isNewEachTime` covers the counter only. No unit test sees the scroll, so it goes on the emulator checklist: fill in the form so Save is below the fold, save with an empty description, see the message; scroll down, save again, see it again. Also with no network once there is a server.
- `extra_checkOrder_soldBeforeFields` (`EditListingUseCaseTest`): no test failed with the field check ahead of the sold check.

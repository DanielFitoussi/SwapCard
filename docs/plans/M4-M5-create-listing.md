# Plan: Create listing (SCR5): M2.1, M3.2, M4.1–M4.5, M5.1, M5.2, S2.1

Approved on 27.12.2026, with the user's decisions and changes in it. Two PRs: PR 1 on `feature/create-listing`, PR 2 on a new branch after the merge.

## Decided by the user

- **D1 Photo.** "Add photo" is hidden, as on SCR8: a control that does nothing explains nothing. A missing photo does not block Publish, and its string is not added yet. **Gap:** the photo part of M4.1 and M4.3 is not met until stages 5.3 and 5.6. It is recorded here, in the status text of `docs/architecture.md`, in the ai-log row and in the hand-off.
- **D2 M5 trigger (SPEC open question 2).** Planned, not answered: `adb shell settings put global http_proxy 10.0.2.2:9`, then `:0` to restore. Step 4.1 verifies it, including that only the card source fails, since a global proxy may also stop Firestore. SPEC.md says so and the question stays open. Until then M5 has only unit tests.
- **D3 Restoring the card.** Two new states for EXPERIENCE.md, the form still usable in both:
  - Restoring: spinner "Loading card…" in the card's place, Publish disabled.
  - Not restored: "Could not load your chosen card.", "Retry", "Choose card".
- **D4 Error position.** Each message sits directly above what is wrong, not at the top as on SCR8. Offline and unreachable sit above Publish.
- **D5 Size.** Two PRs.

Added on 27.12.2026, after PR 1 was merged, from reading PR 2 against the merged code:

- **D6 First empty field.** `firstEmptyField()` in `domain/ListingFields.kt` is the only place that knows the blank rule, and `checkListingFields` uses it. It returns a `ListingField` (condition, price, description, contact, in that order) or null. The ViewModel asks it where the message and the focus go. Edit listing gets the same results as now.
- **D7 Low window.** In portrait with the keyboard open, the message and its field are both in view, at the normal font and at 200%. Only in landscape, when both cannot fit, the focused field wins and the message is one scroll above it.
- **D8 `listingform/FieldNotice.kt`.** The message and the focus reach `ListingFormFields` as one class, in its own file (`MatchingDeclarationName`, REVIEW_LOG 58).
- **D9 `FakeCardRepository.card`** gets a gate and records the ids it is asked for, so the restore tests can hold the in-between state (REVIEW_LOG 47).

## States

No row of the SCR5 table is left for later. Empty and Permission denied cannot occur.

- One `Form(card, fields, error, errorId, handledErrorId, isPublishing)` covers Content, Card chosen, Publishing, Missing field, No card or version, Invalid price, Offline and Card source unreachable. `Published` leaves the screen.
- `card` is None, Restoring, NotRestored or Chosen. After any error the fields keep what was typed.
- **Events:** `ConditionChanged`, `PriceChanged`, `DescriptionChanged`, `ContactChanged`, `OpenToTradeChanged`, `Publish`, `RetryCard`, `ErrorHandled(errorId)`.
- **Navigation lambdas:** `onClose`, `onChooseCard`, `onPublished`.

## Publish rules (A4)

- `PublishListingUseCase(listings, cards, session, profiles)` checks in this order: card and version chosen; `checkListingFields` (empty field, then price); card source reachable.
- Reachability is `cards.variants(id)`. A version no longer listed counts as no version.
- Results: `Published`, `NoCardOrVersion`, `Incomplete`, `InvalidPrice`. `IOException` passes through, as in Edit listing.
- `NewListing(card: ChosenCard, changes: ListingChanges, sellerId: String, sellerName: String)`. The use case fills all four. The repository sets `id` and `createdAt`.
- `InMemoryListingRepository` puts a new listing first in its list, which is sorted only once, at the start.
- The ViewModel catches `CardSourceUnreachableException` **before** `IOException`: unreachable, then offline.
- Retry runs Publish again with the current fields. Both failures are tested with `FakeCardRepository.failure`; neither can happen on the emulator yet.

## The chosen card (SL7, decision 0007)

- `SavedStateHandle`: condition, price, description, contact, switch (each once changed), card id, version. No photo reference until there is a photo.
- The ViewModel collects `ChosenCardStore` in `viewModelScope` and saves id and version. A card in the store wins over the saved one.
- The store's first value after process death is null. **A null from the store never erases the saved id and version.** Only a null answer from `card(id)` and a successful publish do.
- After process death: call `CardRepository.card(id): Card?`, then `choose` it again. It is needed because `variants` has no name or set.
- A failure shows Not restored (D3). Choosing another card cancels the restore. A second Retry cancels the restore before it (added after the review).
- `clear()` runs on success and in `onCleared()`. A rotation or a trip to SCR6 keeps the ViewModel, so neither clears.

## After Publish, second tap, closing

- Already there: newest-first lists, `navigator.showMyListings()`.
- Added: `ListingRepository.publish(NewListing)`, `justPublished: StateFlow<Boolean>`, `publishedShown()`. My listings puts the flag in `Content`, shows the "Listing published." snackbar and sends `PublishedShown` (decision 0006). Changed after the review: leaving the screen counts as shown, so it is sent in a `finally`; a rotation while the snackbar shows ends it, which is accepted.
- A second tap is ignored while `isPublishing`; the spinner also replaces the form.
- Close and Back stay allowed: the publish is cancelled and nothing is saved. With Firestore later, a transaction already sent may still commit; this goes in the hand-off.

## Low window, messages and focus (REVIEW_LOG 53, 55, 56)

- The whole form is one scrolling column with `imePadding`; card section, messages and button scroll with the fields.
- Each failure raises `errorId`. The screen brings the message into view and moves the focus, then sends `ErrorHandled(errorId)`. It acts only while `errorId != handledErrorId`.
- **The handled id is kept in the ViewModel** (`handledErrorId` in `Form`), so a rotation or a return from SCR6 moves no focus and opens no keyboard. Not `rememberSaveable`: after process death `errorId` starts again at 0, and a restored id would swallow a new error.
- Focus is for fields only: Missing field goes to the one `firstEmptyField()` names (D6), Invalid price to price.
- No card or version requests no focus: a Compose `Button` is focusable only outside touch mode (`Focusability.SystemDefined`, checked in the 1.10.4 sources). Its message is brought into view. Offline and unreachable move no focus.
- When the keyboard opens, the message and the field are both still in view; in landscape the field wins if both cannot fit (D7). Only a growing keyboard scrolls; closing it moves nothing (after the review).
- Choosing a card clears the "No card or version" message.
- `ui/InlineError` is a polite live region, so the message is announced (SCR5 accessibility notes). Edit listing and Profile get it too.

## Files (under `app/src/main/java/com/danielfitoussi/swapcard/` unless said)

**PR 1**
- New `listingform/ListingFormFields.kt`: condition, price, description, contact and switch, **moved out of** `editlisting/EditListingStates.kt`. `ui/` cannot hold them (they use `domain/`), so this is a new package.
- New `listingform/ListingFieldActions.kt`, added while building: detekt's `MatchingDeclarationName` wants the class in its own file.
- New `ui/CloseArrow.kt`, moved out of `EditListingScreen.kt`.
- Change `ui/InlineError.kt` (optional button, for Retry; polite live region), `EditListingStates.kt`, `EditListingScreen.kt`.
- New `domain/PublishListingUseCase.kt`. Change `domain/ListingRepository.kt` (with `NewListing`), `domain/CardRepository.kt`, `data/InMemoryListingRepository.kt`, `data/InMemoryCardRepository.kt`.
- Tests: new `domain/PublishListingUseCaseTest.kt`; change `testing/FakeListingRepository.kt`, `testing/FakeCardRepository.kt`, `data/InMemoryListingRepositoryTest.kt`, `data/InMemoryCardRepositoryTest.kt`, `domain/ListingFieldsTest.kt`, `ArchitectureTest.kt` (the new layer). Edit listing's tests stay as they are.
- `app/src/main/res/values/strings.xml` (the four shared form labels renamed).
- Docs: `docs/architecture.md`, `docs/standards.md` (A7 names `listingform/`), `SPEC.md` (D2), `docs/ai-log.md` (`01d1790 (PR #20)` on "3.4 skill-lessons-3", and a new row), this plan.

**PR 2**
- `createlisting/`: `CreateListingUiState.kt`, `CreateListingViewModel.kt`, `CreateListingScreen.kt` (replaces the placeholder and its enum), `CreateListingStates.kt`, `CreateListingPreviews.kt`.
- `listingform/ListingFormFields.kt`: a place for a message above a field, and focus. Edit listing passes none and looks and behaves as now.
- New `listingform/FieldNotice.kt` (D8).
- `domain/ListingFields.kt`: `ListingField` and `firstEmptyField()` (D6).
- `app/src/main/res/values/strings.xml`.
- Tests: new `createlisting/CreateListingViewModelTest.kt`; change `domain/ListingFieldsTest.kt`, `mylistings/MyListingsViewModelTest.kt`, `testing/FakeCardRepository.kt` (D9).
- `mylistings/`: UiState, ViewModel and Screen.
- `di/AppGraph.kt`: accessor `createListingViewModelFactory`, no new `@Provides`.
- `navigation/ListingEntries.kt`: entry with `viewModel {}`, `collectAsStateWithLifecycle`, no Navigator passed to the screen.
- `navigation/ViewModelFactories.kt` and `MainActivity.kt`: `newCreateListingViewModel`.
- Docs: EXPERIENCE.md (D3, D4, and "Add photo" not built yet), `architecture.md`, ai-log, this plan.

## Strings

- PR 2, new, as EXPERIENCE.md writes them: "Choose card", "Change card", "Publish", "Publishing…", "Listing published.", and the five SCR5 messages (missing field, no card, invalid price, offline, unreachable). Plus the D3 texts.
- PR 2, removed: `temporary_choose_card`, `temporary_publish` (searched `app/src/`: only the placeholder uses them).

## detekt (limits: 5 parameters, 6 for constructors, 11 functions)

- Parameters: screen 4, ViewModel 4, factory 1, use case 4, `invoke` 2, `ListingFormFields` at most 4, `ListingFieldActions` 5, entry 2.
- `ViewModelFactories` gets a 7th property; it is a data class, which the rule ignores by default.
- Functions: ViewModel about 9; `InMemoryListingRepository` 9; its interface 8; `ListingEntries.kt` 5.
- SCR5 has 11 previews, hence the separate `CreateListingPreviews.kt`. Changed while building: with their helper they made 12 functions, so `CreateScreenPreview` is in `CreateListingScreen.kt`, as `EditScreenPreview` is. No other new file passes 9.
- `FakeListingRepository` reaches 13; `TooManyFunctions` excludes test folders.

## Tests (TC3)

**PR 1**
- `PublishListingUseCaseTest`: `m4_1_validListing_isPublished`, `s2_1_openToTrade_isPublished`, `m3_2_noCard_isRefused`, `m3_2_versionNotListed_isRefused`, `m4_3_blankField_isIncomplete`, `m4_4_zeroPrice_isInvalid`, `extra_checkOrder_cardBeforeFields`, `m5_1_unreachable_publishesNothing`, `m4_5_offline_publishesNothing`.
- `InMemoryListingRepositoryTest`: `m4_1_publish_isFirstInMyListings`, `extra_publishedShown_clearsFlag`. `InMemoryCardRepositoryTest`: `extra_cardById_findsOrNull`. `ListingFieldsTest`: `extra_leadingZero_priceIsDollars` ("022" is 2200 cents; no such test exists).
- `ArchitectureTest`: new `A7 listingform imports only what a shared form needs` (its own test, because one more rule in the layer test passed detekt's complexity limit), and `listingform/` added to the rules for ViewModels, `data/` and `ui/`.
- Added after the review: `extra_badField_neverAsksTheCardSource`, `m4_5_saveFails_isNotPublished`, `extra_variantsOfUnknownCard_areEmpty`, and `A7 only screens import listingform`; `m4_1_publish_isFirstInMyListings` also checks the stored condition and open to trade. A card id the source no longer has gives no versions.
- Previews: `ListingFormFieldsPreview`, `CloseArrowPreview`, `InlineErrorWithActionPreview`.

**PR 2**
- `CreateListingViewModelTest`, outcomes: `m2_1_chosenCard_isShown`, `m4_1_publish_showsPublishingThenPublished` (gate, checks the arguments), `m4_3_incomplete_keepsInput`, `m4_4_invalidPrice_keepsInput`, `m3_2_noCard_showsMessage`, `m4_5_offline_keepsInput`, `m5_1_unreachable_keepsInput`, `m5_2_retry_publishesWithoutRetyping`, `extra_secondTap_isIgnored`, `extra_sameErrorTwice_isNewEachTime`, `extra_errorHandled_isRemembered`, `extra_chosenCard_clearsNoCardError`.
- Same file, card and state: `extra_typedInput_survivesNewViewModel`, `extra_restore_showsRestoringThenCard`, `extra_restore_unreachable_thenRetry_loads`, `extra_restore_offline_showsNotRestored`, `extra_restore_cardGone_isForgotten`, `extra_restore_newChoice_wins`, `extra_published_clearsStore`, `extra_cleared_clearsStore`.
- If `extra_restore_showsRestoringThenCard` does not fail when a null from the store erases the saved id and version, add `extra_restore_emptyStore_keepsSavedCard`. While building it did fail, so the extra test was not added.
- Where the message goes (D6): in `CreateListingViewModelTest`, `extra_incomplete_pointsAtFirstEmptyField` and `extra_invalidPrice_pointsAtPrice`; in `ListingFieldsTest`, `extra_firstEmptyField_followsFormOrder`.
- `MyListingsViewModelTest`: `m4_1_justPublished_isShown`, `extra_publishedShown_clearsMessage`.
- Added after the review, in `CreateListingViewModelTest`: `extra_restore_retryFailsAgain_showsNotRestored`, `extra_restore_twice_newChoiceWins`, `extra_publishAgain_clearsOldMessage`, `extra_offlineAfterFieldError_hasNoField`.
- Previews: `CreateListing` + `Content`, `CardChosen`, `Restoring`, `NotRestored`, `Publishing`, `Missing`, `NoCard`, `InvalidPrice`, `Offline`, `Unreachable`, `Published` + `Preview`; `MyListingsPublishedPreview`.
- Each new test is seen failing. ViewModel tests break the ViewModel itself. Broken files are copied to the scratchpad and compared with `cmp` after the restore.

## Order and checks

- PR 1 slices: (1) domain, data, fakes and their tests; (2) `listingform/`, `ui/`, Edit listing, strings, `ArchitectureTest`; (3) docs.
- After each slice run test, assembleDebug and `detekt detektMain detektTest`; lint at the end.
- Emulator, PR 1: Edit listing looks and saves as before.
- Emulator, PR 2: publish from the Feed and from My listings, "022" shows $22.00, the three input errors and their focus, **the message and the focused field both in view with the keyboard open in portrait, at the normal font and at 200%** (in landscape the field may win), rotation and a trip to SCR6 after an error move no focus, `am kill` restore, landscape with keyboard at 200% font, light and dark.

## Not met after this

- The photo (D1) and the card image in M2.1 (`Listing` has no image).
- M4.5 and M5 on the phone, and the two-phone checks (S2.1, T5.1).
- TalkBack is not checked.

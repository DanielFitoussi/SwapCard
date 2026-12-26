# Plan: Listing details (SCR4): M7, M8.3, C7, S1, C9

Approved on 26.12.2026.

## Decided
- Listing id: Metro assisted injection on Metro 0.6.5 and Kotlin 2.2.10, no version change: `@Inject` on the ViewModel, `@Assisted listingId`, `@AssistedFactory`.
- Note: lecture 7 uses `@AssistedInject`, which needs Metro 0.6.7. The version upgrade can be its own small PR later. This note goes into the saved plan and the hand-off.
- Owner until step 5.1: `SessionRepository` in `domain/`, in memory, always `sample-me`. Owner view = Blastoise, Sold (owner) = Snorlax, buyer = opened from Feed.
- Delete and Mark as sold are built now, with use cases.
- Tags are a non-clickable Surface. Back to listings is `navigator.goBack()`.
- Left for later: market price (always "Market price unavailable"), images (`surfaceVariant` boxes with the final content descriptions, so M7.1 stays unmet), offline (waits for Room).

## Use cases (A4)
- `ViewListingUseCase` returns `Unavailable` or `Shown(listing, allowedActions)`. It alone decides which of Edit, Mark as sold and Delete show: own active listing all three, own sold listing Delete only, another user's none.
- `DeleteListingUseCase` returns a sealed result, checked in this order: `NotFound`, `NotOwner`, `Deleted`.
- `MarkAsSoldUseCase` returns a sealed result, checked in this order: `NotFound`, `NotOwner`, `AlreadySold`, `Sold`.
- `NotOwner`, `AlreadySold` and an `IOException` show the failed Snackbar. `NotFound` ends in Unavailable.

## State table (EXPERIENCE state → UiState, way out)
- Loading → `Loading`; the answer arrives.
- Load error → `Error`; `Retry`.
- Unavailable (deleted, or sold to a non-owner) → `Unavailable`; `onBack`.
- Content, Owner view, Sold (owner) → `Content(listing, allowedActions, dialog, failed, isWorking)`; back, `onEdit`, `AskDelete`, `AskMarkAsSold`. The screen only reads `allowedActions`.
- Confirm delete, Confirm mark as sold → `Content.dialog`; `ConfirmDialog`, `DismissDialog`.
- While `isWorking`, the dialog stays open with its confirm button disabled. The ViewModel also ignores a second `ConfirmDialog`, and `DismissDialog`.
- Delete failed, Mark as sold failed → `Content.failed`, a Snackbar; `FailureShown` clears it.
- After a successful delete → `Deleted`; `onDeleted` in a `LaunchedEffect` (A3). The emptied listing must not flash Unavailable first.
- Empty and Permission denied cannot occur.

## After a delete
- `onDeleted` is `navigator.showMyListings()`, which already exists. It first pops the current tab's stack to its root, then switches to My listings.
- Opened from My listings: the stack goes from `[MyListings, ListingDetails]` to `[MyListings]`. The tab is already current, so nothing is pushed: there is no second My listings.
- The details entry is removed from the stack, so Back goes to Feed and never to the deleted listing.

## Events, navigation, signatures (detekt: 5 function, 6 constructor parameters)
- `ListingDetailsEvent`: `Retry`, `AskDelete`, `AskMarkAsSold`, `ConfirmDialog`, `DismissDialog`, `FailureShown`.
- `ListingDetailsNavigation(onBack, onEdit, onDeleted)`.
- `ListingDetailsScreen(uiState, onEvent, navigation, modifier)`: 4.
- `ListingDetailsViewModel(listingId, viewListing, deleteListing, markAsSold)`: 4.
- `ListingDetailsEntry(newViewModel, navigation)`: 2. `SwapCardApp` goes to 4 parameters and `SwapCardApp.kt` to 10 functions.

## Files (under `app/src/main/java/com/danielfitoussi/swapcard/`)
- `domain/`: new `FullListing.kt` (listing, seller id and name, description, contact; no login email, M7.3), `SessionRepository.kt`, `ViewListingUseCase.kt`, `DeleteListingUseCase.kt`, `MarkAsSoldUseCase.kt`. `ListingRepository.kt` gains `listing(id)`, `delete(id)`, `markAsSold(id)`.
- `data/`: `InMemoryListingRepository.kt` holds changeable lists, so Feed and My listings update too; new `InMemorySessionRepository.kt`.
- `listingdetails/`: `ListingDetailsUiState.kt`, `ListingDetailsViewModel.kt`, `ListingDetailsScreen.kt` (replaces the placeholder), `ListingDetailsContent.kt`, `ListingDetailsStates.kt`.
- `ui/StatusTag.kt`: moved out of `mylistings/OwnListingRow.kt`, used by both. Also reused: `MessageCard`, `LoadingIndicator`, `formatUsd`, `listingtext` labels, `RetryableLoad`.
- `di/AppGraph.kt`: accessor `listingDetailsViewModelFactory`; new `@Provides` `provideSessionRepository`.
- `navigation/SwapCardApp.kt`: `ListingDetailsEntry` with `viewModel {}` and `collectAsStateWithLifecycle`, no Navigator passed to the screen.
- `MainActivity.kt`: passes `newListingDetailsViewModel = { id -> graph.listingDetailsViewModelFactory.create(id) }`.
- `res/drawable/ic_arrow_back.xml` (autoMirrored), `res/values/strings.xml`.

## Look (from DESIGN.md)
- Cards `surfaceContainerLow`, padding `m`; screen margin `l`; gaps `m`. Image boxes: medium shape.
- Name `titleMedium`, details `bodyMedium`, dialog title `titleLarge`, dialog background `surfaceContainerHigh`.
- Open to trade: `tertiaryContainer`/`onTertiaryContainer`. Sold: `surfaceContainerHighest`/`onSurfaceVariant`.
- Error card `errorContainer`/`onErrorContainer`; outlined button border `outline`, set explicitly. The information parts are not clickable.

## Strings
- New: "Loading listing…", "Could not load this listing.", "This listing is no longer available", "Back to listings", "Official image of %1$s", "Seller photo of %1$s", "Condition: %1$s", "Asking price: %1$s", "Market price (TCGplayer)", "Market price unavailable", "Picture of %1$s, the seller", "Contact details: %1$s", "Mark as sold", "Delete", "Cancel", "Back".
- Dialogs and failures: "Delete this listing?", "It disappears for everyone. This cannot be undone.", "Mark as sold?", "It disappears from other users' listings. This cannot be undone.", "No network. The listing was not deleted.", "No network. The listing was not marked as sold."
- Reused: title, Retry, Edit, Open to trade; `my_listings_sold` is renamed `listing_sold`.
- Remove `temporary_edit` (only the SCR4 placeholder uses it). Keep `placeholder_listing_id` (SCR8 uses it).

## Tests (TC3: each seen failing once)
- `ListingDetailsViewModelTest`: `m7_1_listing_showsDetailsAndAllowedActions`, `m7_2_missingListing_isUnavailable`, `c9_1_beforeAnswer_isLoading`, `c9_2_loadFails_isError`, `c9_2_retry_loadsAgain`, `c7_1_askDelete_opensDialog`, `c7_1_confirmDelete_isDeleted`, `c7_1_confirmTwiceWhileWorking_deletesOnce`, `c7_2_deleteFails_keepsListing`, `s1_1_markAsSold_showsSold`, `s1_1_confirmTwiceWhileWorking_marksOnce`, `s1_3_markFails_staysUnsold`, `extra_dismiss_closesDialog`, `extra_failureShown_clearsIt` (the Snackbar shows once).
- `ViewListingUseCaseTest`: `m7_2_missingListing_isUnavailable`, `s1_2_soldListing_isUnavailableToOthers`, `c6_4_otherUser_hasNoActions`, `extra_ownActiveListing_allowsAllThree`, `s1_1_ownSoldListing_allowsDeleteOnly`.
- `DeleteListingUseCaseTest`: `extra_missingListing_isNotFound`, `c7_3_otherUser_isNotOwner`, `c7_1_owner_deletes`.
- `MarkAsSoldUseCaseTest`: `extra_missingListing_isNotFound`, `s1_4_otherUser_isNotOwner`, `extra_otherUsersSoldListing_isNotOwner` (the order), `extra_alreadySold_isAlreadySold`, `s1_1_owner_marks`.
- `NavigatorTest`: `c7_1_showMyListingsFromDetails_leavesOneRoot_backShowsFeed`.
- `testing/FakeListingRepository.kt` gains the three methods, a call count and a way to hold an action (kept within detekt's 11 functions); new `testing/FakeSessionRepository.kt`.

## Previews (`@ThemePreviews`)
- `ListingDetails` + `Loading`, `Error`, `Unavailable`, `Deleted`, `Buyer`, `Owner`, `SoldOwner`, `ConfirmDelete`, `ConfirmSold`, `Working`, `DeleteFailed`; plus `StatusTagPreview`.

## Slices (tests and the four checks after each)
1. Move the tag to `ui/`.
2. Domain, data, fakes and use-case tests.
3. UiState, ViewModel, screen, graph, navigation and tests together: the placeholder already declares `ListingDetailsEvent` (REVIEW_LOG 38, 41).
4. Docs.

## Docs
- `docs/navigation.md` section 5: replace the `assistedMetroViewModel` line with Metro assisted injection and `viewModel {}`.
- `docs/ux/EXPERIENCE.md`: line 392 becomes "Surface (non-clickable tag): The Open to trade and Sold tags. A status is information, not an action." The Component cells on lines 401 and 403 change the same way. SCR3 stays as is.
- `docs/architecture.md`: status, graph notes, and the use case in "Who decides what". `SPEC.md`: Listing details becomes "in progress".
- `docs/ai-log.md`: add `80f1957` (PR #14) to the "3.4 cleanup" row, and a new row for this work.
- Save the approved plan as `docs/plans/M7-listing-details.md`, with the Metro note from "Decided".

## Not checked by me (emulator)
- M7.1, M7.3, C7.1, S1.1, rotation, 200% font, light and dark, Back from Feed and from My listings.
- Delete from My listings: you land on one My listings, without the listing. Back goes to Feed, and no Back ever shows the deleted listing.
- No commit or push. The hand-off lists anything odd, and repeats the Metro note.

## After review
Added on 26.12.2026, after the reviewer agent's report. Each test was seen failing with its logic broken.
- `s1_2_soldListing_leavesTheFeed` (`InMemoryListingRepositoryTest`): S1.2 had no test for the Feed's sold filter.
- `c9_2_retry_showsLoadingWhileItWaits` (`ListingDetailsViewModelTest`): no test failed when Retry stopped showing Loading.
- `c7_3_notTheOwnerAnyMore_deleteReportsFailure` (same file): no test failed when the ViewModel ignored a refusal to delete.
- `extra_soldMeanwhile_markReportsFailure` (same file): no test failed when the ViewModel ignored a refusal to mark as sold.
- `c7_3_askWhatIsNotAllowed_opensNoDialog` (same file): no test failed with the `allowedActions` check in `ask` removed.
- Edit button border in My listings (`OwnListingRow.kt`): it used the Material default, `outlineVariant`, while `DESIGN.md` gives outlined buttons `outline`.

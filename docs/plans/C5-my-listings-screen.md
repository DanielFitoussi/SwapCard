# Plan: My listings screen, SCR7 (C5.1, C5.2, C9.1, C9.2)

Step 3.4, branch `feat/my-listings-screen`. Approved on 25.12.2026.

## Decided by the user
- Left for later: Delete and Mark as sold (after Account, no buttons until then), Published (with Create listing), both offline states (with Room).
- Shared code: parts with no domain type go to `ui/`, version and condition labels to a new `listingtext/`.
- `listingtext/` may import `domain/` and `ui/` (and `R`, for the strings), never `data/` or a feature package.

## Shared code (slice 1)
- New: `ui/MessageCard.kt` and `ui/LoadingIndicator.kt` (each with a `@ThemePreviews` preview, U11), `ui/FormatUsd.kt`, `listingtext/ListingLabels.kt`.
- `feed/FeedStates.kt` and `feed/ListingRow.kt` use them; the Feed looks the same.
- `ArchitectureTest.kt`: add `listingtext` as a known package with that import rule, seen failing once (TC3).
- Also there, so it cannot be a way around A7: `data/` and `ui/` may not import `listingtext/`.
- `docs/architecture.md`: a `listingtext/` row, and feature screens may import it.
- `docs/standards.md`: add `listingtext/` to A7's package list.
- Run the tests (Feed tests) and `assembleDebug` before going on.

## States
- Loading → `Loading`; no data.
- Content → `Content(listings)`; active rows have title tap and Edit, sold rows title tap only.
- Empty → `Empty`; "Create a listing".
- Load error → `Error`; Retry.
- Published, both confirms, both failures, both offline: later. Permission denied cannot occur.
- `MyListingsEvent`: `Retry` only. Lambdas: `onCreateListing`, `onOpenListing(id)`, `onEditListing(id)`.

## Files (under `app/src/main/java/com/danielfitoussi/swapcard/`)
- `domain/Listing.kt`: add `sold`, default false. `domain/ListingRepository.kt`: add `myListings()`.
- `data/InMemoryListingRepository.kt`: one active and one sold sample of my own.
- `mylistings/MyListingsUiState.kt`, `MyListingsViewModel.kt` (new); `MyListingsScreen.kt` (replaces placeholder and enum); `OwnListingRow.kt` (new); `MyListingsStates.kt` (only if detekt needs it).
- `di/AppGraph.kt`: `val myListingsViewModel`; no new `@Provides`. `MainActivity.kt`: `newMyListingsViewModel = { graph.myListingsViewModel }`.
- `navigation/SwapCardApp.kt`: `MyListingsEntry` with `viewModel {}` and `collectAsStateWithLifecycle`, no Navigator to the screen; remove `TEMPORARY_LISTING_ID`.

## Strings (`res/values/strings.xml`)
- New: "Loading your listings…", "You have not posted any listings", "Listings you post show here.", "Create a listing", "Could not load your listings.", "Active", "Sold", "Edit", and "Edit %1$s" for screen readers.
- Remove `temporary_create_listing` (only My listings uses it). Keep `temporary_open_listing` (`PlaceholderScreen` preview) and `temporary_edit` (Listing details).

## Tests (TC3 applies: each seen failing)
- `testing/FakeListingRepository.kt`: separate answers for `myListings()`.
- `mylistings/MyListingsViewModelTest.kt`: `c9_1_beforeTheFirstListings_isLoading`, `c5_1_onlyMyListings_areShown`, `c5_2_noListings_isEmpty`, `c9_2_loadingFails_isError`, `c9_2_retry_showsLoadingWhileItWaits`, `c9_2_retry_loadsTheListingsAgain`, `c9_2_comingBackAfterARetry_doesNotShowLoadingAgain`.
- Previews (`@ThemePreviews`): `MyListingsContentPreview`, `MyListingsLoadingPreview`, `MyListingsEmptyPreview`, `MyListingsErrorPreview`, `OwnListingRowPreview`.
- By the user on the emulator: rows, title and Edit taps (the next screen is still a placeholder), rotation, 200% font, light and dark. Empty and Error only show in previews.

## Order, checks, docs
- Slices: shared code (checked first); domain and data; ViewModel and tests; screen, DI and navigation. Then test, assembleDebug, lint, detekt.
- Docs: this file, My listings "in progress" in `SPEC.md`, a row in `ai-log.md`, `architecture.md`. No commit or push.
- Limit: "only mine" (C5.1) rests on sample data until there is sign-in.
- Not blocking: "How are C3.2 (session no longer valid) and M5 (card source unreachable while the phone is online) triggered for a check?" (C3.2, M5 are not used).

## Changes during the build
- Slices 3 and 4 were compiled together: the placeholder's `MyListingsEvent` enum had the same name as the new event type.
- The three lambdas are grouped in `MyListingsNavigation` (in `MyListingsUiState.kt`): as separate parameters the screen had six, and detekt's `LongParameterList` allows five.
- `MyListingsStates.kt` was not needed.

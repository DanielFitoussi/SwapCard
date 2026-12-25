# Plan: Feed skeleton (C9.1, C9.2; groundwork for M6.1, M6.2, T3.1)

Step 3.3e, branch `feat/skeleton-feed`. Approved on 25.12.2026 with two answers:

1. **Metro version.** `.\gradlew.bat buildEnvironment` resolves `kotlin-gradle-plugin` 2.2.10, the same as `libs.versions.toml`. Metro 0.6.5 is the newest release the compatibility table lists for it. Kotlin is not raised.
2. **Open question, does not block.** "**Listings removed elsewhere.** How does a refresh drop a listing from Room that another phone deleted or sold? Answer before the Feed is built." This slice has no Room or refresh (M6.3, C7.1, S1.2 are not used).

The ViewModelStore decorator is already in `navigation/NavigationState.kt`, so nothing is added for it.

## Files
Paths are under `app/src/main/java/com/danielfitoussi/swapcard/` unless shown.

- `domain/Listing.kt` (domain, new): id, card, set, version, condition, price in cents, trade flag, `Instant`. A7, K2, K6.
- `domain/ListingRepository.kt` (domain, new): a `Flow` of listings, newest first. A7, L5.
- `data/InMemoryListingRepository.kt` (data, new): a few samples, sorted here. A5, A7, L5.
- `di/AppGraph.kt` (di, new): Metro graph, one repository instance, provides `FeedViewModel`. A5.
- `di/SwapCardApplication.kt` (di, new): holds the graph, so rotation keeps it. A1, A7.
- `app/src/main/AndroidManifest.xml`: names that class. L3.
- `MainActivity.kt`: passes a ViewModel factory to `SwapCardApp`, so `navigation/` never imports `di/`. A7.
- `feed/FeedUiState.kt` (feed, new): Loading, Empty, Error, Content, and `FeedEvent`, which holds only Retry. Navigation is not a ViewModel event: `FeedScreen` takes `onCreateListing` and `onOpenListing(id)` as separate lambdas (the user's correction during the build, lecture 7 prompt C1.1; SL1 in `docs/standards.md` is updated to match). A2, SL1, SL2, SL6.
- `feed/FeedViewModel.kt` (feed, new): `stateIn` StateFlow, `onEvent`, Retry; only `IOException` becomes Error. A1, A2, A3, K3.
- `feed/FeedScreen.kt` (feed): four states, top bar, "New listing" FAB, state and lambdas only. A8, SL1, SL3, SL6, U1-U6, U11, U12.
- `feed/FeedStates.kt` (feed, new, added during the build): the Loading, Empty and Error views, split out because `FeedScreen.kt` passed detekt's `TooManyFunctions`. U1-U3.
- `feed/ListingRow.kt` (feed, new): text row with trade tag, lazy with `key`, no photo yet. SL5, U1-U3, U6, U11.
- `navigation/SwapCardApp.kt` (navigation): collects state; a row tap passes its real id. A7, A8, T3.1.
- `app/src/main/res/values/strings.xml`: exact EXPERIENCE.md texts; the two temporary Feed strings stay, because My listings still uses them. U3.
- `app/src/main/res/drawable/ic_add.xml` (new): FAB icon. U12.
- `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`: the dependencies below.

## Tests
- `app/src/test/java/com/danielfitoussi/swapcard/testing/FakeListingRepository.kt` (new): emits or fails on demand.
- `app/src/test/java/com/danielfitoussi/swapcard/feed/FeedViewModelTest.kt` (new): Loading `c9_1_`, Error and Retry `c9_2_`, Content `m6_1_`, `extra_empty` (Empty has no check id). TC1, TC3.
- Emulator, by the user: sample rows, newest first (M6.2), row tap, FAB, rotation, light and dark.

## New dependencies
- Metro Gradle plugin `dev.zacsweers.metro` 0.6.5: https://zacsweers.github.io/metro/latest/compatibility/
- `androidx.lifecycle:lifecycle-viewmodel-compose` 2.11.1: https://developer.android.com/jetpack/androidx/releases/lifecycle
- `org.jetbrains.kotlinx:kotlinx-coroutines-test` 1.9.0 (test only), matching Lifecycle: https://dl.google.com/dl/android/maven2/androidx/lifecycle/lifecycle-viewmodel-android/2.11.1/lifecycle-viewmodel-android-2.11.1.pom

## Slices
1. domain and data.
2. Gradle and di.
3. ViewModel and tests.
4. Screen and navigation.

## Docs
`docs/ai-log.md` gets one row, Feed becomes "in progress" in `SPEC.md`, and `docs/architecture.md` says what of the Feed exists (added after the build).

## Not in this plan
Search, filter, paging, refresh, offline states, photos, Coil, Room, Firebase, Ktor, other screens, use cases, Hilt, Koin, `metrox`, file-writing scripts, commits.

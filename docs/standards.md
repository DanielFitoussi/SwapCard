# SwapCard coding standards

In a review, cite a rule by its id (for example K1). The UI is English only. Retired ids are not reused.

Checked by: **reviewer** is the reviewer agent and then a person. **detekt** runs in CI (.github/workflows/ci.yml). A name ending in **Test** is a unit test. **planned (step n)** is a test that does not exist yet. **check-layers** is a Claude Code hook (.claude/hooks/check-layers.sh) that checks `domain/` after each Edit or Write. **ArchitectureTest** reads only import lines, file names and folders, and detekt covers only part of some rules, so the reviewer stays on those rows. A new feature package is added to the list in ArchitectureTest.

## Architecture

| Id | Rule | Why | Checked by |
|---|---|---|---|
| A1 | No ViewModel, `object` or companion object holds an Activity, Context or View. A ViewModel imports no `R` class and no Compose type. | It leaks the Activity, and a ViewModel must run in a unit test. | ArchitectureTest, reviewer |
| A2 | One ViewModel and one UiState per screen. Mutable state is private; the UI gets a read-only `StateFlow`. `uiState` is built with `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ...)`. | One writer, and the upstream flows stop when nobody is watching. | reviewer |
| A3 | A message to the user is a value in the UiState: no `SharedFlow` or `Channel` to a screen. A one-time message (a snackbar) is cleared when the screen reports it as shown. A form error stays until the user submits again, or until a fix its screen watches for. A screen leaves after a delete only when the state says it happened, never on the line after the event. | An event is lost during a rotation, and a delete can fail. | ArchitectureTest, reviewer |
| A4 | Owner, sold and field rules are decided in `domain/` use cases, never in a composable or ViewModel. No use case that only forwards a call to a repository. | The next button forgets the check. | reviewer |
| A5 | Outside `data/`, only `di/` names a repository implementation. Dependencies arrive through the constructor, with Metro: no Hilt or Koin. | An implementation can be shared, and replaced in a test. | ArchitectureTest, reviewer |
| A6 | No `GlobalScope`, `runBlocking` or raw `Thread` in app code. | Nobody can cancel that work. | ArchitectureTest, reviewer |
| A7 | Each file is in a feature package, `domain/`, `data/`, `di/`, `listingform/`, `listingtext/`, `loading/`, `navigation/` or `ui/` (`MainActivity` excepted), and imports nothing in the "Never imports" column of [architecture.md](architecture.md). | Dependencies point inward, so Room or Firebase can change without touching a screen. | ArchitectureTest, check-layers, reviewer |
| A8 | The UI collects with `collectAsStateWithLifecycle()`, never `collectAsState(`. | Collection stops in the background. | ArchitectureTest, reviewer |

## Data

| Id | Rule | Why | Checked by |
|---|---|---|---|
| DA1 | Firestore offline persistence is off, and screens read listings only from Room. | The brief (point 5) does not count Firebase's offline features as the local store, and two read paths can disagree (decisions [0001](decisions/0001-firestore-and-cloudinary.md), [0002](decisions/0002-screens-read-from-room.md)). | reviewer |
| DA2 | A listing change is a Firestore transaction, and Room is updated only after it succeeds. Provisional until lecture 9. | A change made with no network must be refused, not queued (decision [0004](decisions/0004-writes-are-transactions.md)). | reviewer |
| D1 | The app has one Room database, one Ktor `HttpClient` and one Coil `ImageLoader`, each built once by the Metro graph and passed in (A5). `SwapCardApplication` hands the `ImageLoader` to Coil, so a screen never builds or names one. | A second database misses the other's updates, each client has its own connections, and each loader has its own memory cache. | reviewer |
| D2 | Room, DataStore and network calls are `suspend` or return a `Flow`, never on the main thread (this is L5; a finding cites L5). | The UI freezes. | reviewer |
| D3 | A change to a Room entity comes in one pull request with a new database version, a migration and a migration test. Never `fallbackToDestructiveMigration`: it empties the database. | An updated app would crash, or lose the saved listings. | reviewer; test planned (first version change after step 4.2) |
| D4 | The Room entity, the JSON or Firestore type and the `domain/` model (such as `Listing`) are three separate types, mapped in `data/` (A7, K5). | A change in an API or a table stops at the mapper. | CardRepositoryImplTest (the JSON types), ListingRepositoryImplTest and ProfileRepositoryImplTest (the Room entities), reviewer |
| D5 | Room, DataStore and Firestore hold values (cents, enum names, times), never text made for the screen such as "$120.00" or "Near Mint" (K6, U3). | A value can be sorted, compared and worded again. | reviewer |
| D6 | For what Room keeps, listings and profiles: screens read Room, and a network answer is written to Room (DA1, DA2). Card search, versions, market price and card sets are not stored ([SPEC.md, What is cached](../SPEC.md#what-is-cached)). | One read path, and saved listings show offline. | reviewer |
| D7 | Every network request has a time limit, and every failure (no network, time-out, refusal, unreachable card source, unreadable answer) ends in a state the user sees (A3, K3, SL6). A time limit on a Firestore transaction is settled in the Firestore step. | No endless loading and no crash. | CardRepositoryImplTest (the card source's time limits and failures), reviewer |
| D8 | A bookmark is the server's time, never the phone's. Rows are saved first, the bookmark or `feedOldestLoaded` last (decision [0010](decisions/0010-refresh-from-a-bookmark.md)). | A wrong phone clock or a stop halfway would skip changes for good. | reviewer; test planned (stage 5, with Firestore) |
| D9 | A single value goes in DataStore, rows in Room, a picture in a file (Coil's cache). The app writes no password, token or API secret to any of them (SL7, CLAUDE.md Never-3). | Anything stored on the phone can be read or copied. | reviewer |

## Kotlin

| Id | Rule | Why | Checked by |
|---|---|---|---|
| K1 | No `!!`. Handle the null or change the type. | It crashes. | detekt, reviewer |
| K2 | A model is a data class. A value that is one of several cases is a sealed type or an enum. | The compiler checks that every case is handled. | reviewer |
| K3 | No `catch` that is empty, swallows the exception or catches a generic type. | The failure vanishes. | detekt, reviewer |
| K5 | JSON only through kotlinx.serialization. | One library for one job. | ArchitectureTest, reviewer |
| K6 | A point in time is a `java.time.Instant`, never a `String`. | It sorts and compares correctly. | reviewer |
| K7 | A function stays within the default threshold of detekt's `LongMethod`. | A short function can be read and tested. | detekt |

## Lifecycle

| Id | Rule | Why | Checked by |
|---|---|---|---|
| L1 | Every register or add-listener call has its unregister in `onStopOrDispose` or `onDispose`. | The listener leaks. | reviewer |
| L3 | The manifest declares no dangerous permission unless its screen has a rationale and a denied state. | Least permission. | reviewer |
| L4 | No call to a deprecated API, and no `@Suppress("DEPRECATION")`. | A deprecated API can be removed. | detekt, reviewer |
| L5 | Network, database, file and image-decoding functions are `suspend` or return a `Flow`. A blocking call runs off the main thread, on an injected dispatcher. | The UI freezes. | detekt, reviewer |

## UI

| Id | Rule | Why | Checked by |
|---|---|---|---|
| U1 | Outside `ui/theme/`: no `Color(...)`, font size, font weight or corner shape. They come from `MaterialTheme`. | One theme changes the whole app. | reviewer |
| U2 | Outside `ui/theme/`: spacing comes from `MaterialTheme.spacing`, and text has no fixed height. | Large fonts are not cut off. | reviewer |
| U3 | No user-visible string literal; strings are in resources, and counts use plurals. | One place for text. | reviewer |
| U4 | Material 3 only: no layout XML, View Binding, Fragment or AppCompat. | The course stack. | ArchitectureTest, reviewer |
| U5 | `start` and `end`, never `left` and `right`; directional icons are autoMirrored. | The layout stays correct if right-to-left is ever turned on. | reviewer |
| U6 | `clickable` comes before `padding`; a touch target is at least 48 dp. | It is easy to tap. | reviewer |
| U8 | The app has its own light and dark color schemes, generated from a seed color. | Brief point 8. | ColorSchemeTest, reviewer |
| U9 | The theme follows the system light or dark setting. | Brief point 8. | reviewer |
| U10 | Dynamic color on Android 12 and later, with our own schemes on older versions. | Brief point 8. | reviewer |
| U11 | Every screen and shared component has a `@ThemePreviews` preview. | Both themes are seen before a run. | reviewer |
| U12 | Every icon and image has a `contentDescription` from a resource, or `null` with a comment saying what names it. | Screen readers. | reviewer |
| U13 | No `androidx.compose.material:material` dependency and no `androidx.compose.material.` import. | Brief point 8 forbids Material 2. | ArchitectureTest, reviewer |

## Screens and lists

| Id | Rule | Why | Checked by |
|---|---|---|---|
| SL1 | A screen is stateless: it takes its UiState, one `onEvent` lambda for what the ViewModel handles, a lambda for each navigation it starts, and a `Modifier`. The lowest common parent owns the state. | It can be previewed with any state. | reviewer |
| SL2 | A UiState holds only `val`s and read-only collections (`List`, not `MutableList`). Replace, don't mutate. | Compose sees every change. | detekt, reviewer |
| SL3 | No I/O, sorting or filtering in a composable body: use `remember(keys)` or a pure function outside it. | The body runs again often. | reviewer |
| SL4 | A side effect runs only in an effect API (`LaunchedEffect`, `DisposableEffect` ...) with the right key. | Recomposition would repeat it. | reviewer |
| SL5 | A list whose size comes from data is lazy, with `key` and, for mixed rows, `contentType`. | Only visible rows are built, and each keeps its state. | reviewer |
| SL6 | A list screen has Loading, Empty, Error and Content, with the texts from [ux/EXPERIENCE.md](ux/EXPERIENCE.md). | No blank screens. | reviewer |
| SL7 | Input in the create and edit listing forms, and on Pick card (SCR6) the typed text, the tapped card's id and the chosen version, that must survive process death is in `SavedStateHandle`. No images or lists in it. Search text and filters follow the same rule once [open question 1 in architecture.md](architecture.md#open-questions) is decided. A password is never put in `SavedStateHandle` or other saved state. | Android may kill the app in the background, and saved state is small (decision [0007](decisions/0007-forms-survive-process-death.md)). | reviewer |

## Testing

| Id | Rule | Why | Checked by |
|---|---|---|---|
| TC1 | Every `XViewModel.kt` has an `XViewModelTest.kt`. | Its logic stays checked. | ArchitectureTest, reviewer |
| TC2 | `ci.yml` runs detekt, the build, the tests and lint. | Nothing merges unchecked. | reviewer |
| TC3 | Every new test was seen failing once with its logic broken, and the PR description says so. | A test that cannot fail checks nothing (brief point 9). | reviewer |

## Navigation

Navigation 3 (SPEC.md open question 1). Keys, back stacks and back rules: docs/navigation.md. Library rules: the navigation3 skill (step 2.5).

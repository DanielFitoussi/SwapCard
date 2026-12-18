# SwapCard coding standards

In a review, cite a rule by its id (for example K1). The UI is English only.

## Architecture
Source: llms.txt point 2, `CLAUDE.md`.

- **A1** MVVM and UDF: one ViewModel and one UiState per screen; state flows down, events flow up.
- **A2** ViewModels expose StateFlow; screens never call a repository or Firebase directly.
- **A3** Data goes through a repository. Room is the local store, not Firebase's offline features.
- **A4** Ktor for the TCGdex REST API, Metro for DI, Coil for images only.
- **A5** No duplicated code; short functions, as detekt's `LongMethod` checks, default threshold.
- **A6** One package per feature (screen, ViewModel, UiState), plus `data/` for repositories, Room and Ktor.

## Kotlin
Source: lecture 2.

- **K1** No `!!`. Handle the null or change the type.
- **K2** Models are data classes; states are sealed.
- **K3** Errors are values or specific exceptions, never swallowed.
- **K4** No `GlobalScope`, `runBlocking` or raw threads.
- **K5** JSON via kotlinx.serialization only.
- **K6** Time is `java.time.Instant`, never a `String`.

## Lifecycle
Source: lecture 3.

- **L1** Every register has its unregister: `LifecycleStartEffect` / `onStopOrDispose`.
- **L2** Never keep an Activity, Context or View in an object.
- **L3** Least permission, with a rationale and a denied screen.
- **L4** Current APIs only; name the developer.android.com page for each Android API used, in the PR description.
- **L5** Nothing slow on the main thread: network, database, file I/O and image decoding.

## UI
Source: lecture 4; U8 to U10 from llms.txt point 8; U11 from `SPEC.md` T8.7.

- **U1** Colours, type and shapes from `MaterialTheme` only.
- **U2** Spacing from `MaterialTheme.spacing`; no fixed height on text.
- **U3** Every string in resources; counts use plurals.
- **U4** Material 3 only; no XML layouts, no View Binding.
- **U5** start/end; directional icons autoMirrored.
- **U6** Size, clickable, then padding; targets at least 48 dp.
- **U7** Small components, as detekt's `LongMethod` checks, default threshold, each with `@ThemePreviews`.
- **U8** The app has its own light and dark colour schemes, generated from a seed colour.
- **U9** The app follows the system light or dark setting.
- **U10** Dynamic colour on Android 12 and later, with a fallback to our own schemes.
- **U11** Every screen has light and dark previews.
- **U12** Images and icon buttons have content descriptions.

## Screens and lists
Source: lecture 5.

- **SL1** Screens are stateless: state and one `onEvent` lambda in. The lowest common parent owns the state.
- **SL2** State holds immutable values: `List`, not `MutableList`. Replace, don't mutate.
- **SL3** No I/O, sorting or filtering in a composable body: `remember(keys)` or a pure function.
- **SL4** Side effects only in effect APIs (`LaunchedEffect`, `DisposableEffect` ...) with the right key.
- **SL5** Lists whose size comes from data are lazy, with `key` and, for mixed rows, `contentType`.
- **SL6** Every list screen has Loading, Empty, Error and Content, with the texts from `docs/ux/EXPERIENCE.md`.

## Testing and checks
Source: llms.txt points 9 and 10.

- **TC1** Every ViewModel has unit tests.
- **TC2** detekt runs in CI (.github/workflows/ci.yml) and must pass.

## Navigation

Navigation 3 (SPEC.md open question 1). Keys, back stacks and back rules: docs/navigation.md. Library rules: the navigation3 skill (step 2.5).

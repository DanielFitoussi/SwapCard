---
name: new-screen
description: SwapCard's step-by-step procedure for adding one screen of docs/ux/EXPERIENCE.md (SCR1 to SCR9) as a full vertical slice, the way the Feed was built - state table to UiState, ViewModel, screen, Metro graph, navigation entry, strings, tests and previews. Use whenever the user asks to build, add, implement, finish or "do" a screen, or to replace a placeholder screen ("build the Profile screen", "add My listings", "do SCR4", "make login real"), and whenever a feature plan adds a screen, even if they never say "screen" or "slice". Use it together with build-feature. Not for fixing a bug in an existing screen, changing the theme or editing the spec files.
---

# new-screen

The screen part of `build-feature`. That skill owns reading the spec, gaps, the plan and the wait for approval, verifying, docs and the hand-off; if you are not already inside it, start there. This skill says what one screen adds to each.

The rules are in `CLAUDE.md` and `docs/standards.md`; the ids below point to them. Navigation code follows the `navigation3` skill.

The example is the Feed. Read it before planning, and copy its shape rather than inventing one:
- `app/src/main/java/com/danielfitoussi/swapcard/feed/`
- `app/src/test/java/com/danielfitoussi/swapcard/feed/FeedViewModelTest.kt` and `testing/FakeListingRepository.kt`
- `di/AppGraph.kt`, `FeedEntry` in `navigation/TabEntries.kt`, `navigation/ViewModelFactories.kt`, `MainActivity.kt`
- `docs/plans/C9-feed-skeleton.md`

## The plan names

Steps 2 to 7 go in the plan, before the wait for approval. Check the plan against this list:
- [ ] the state table of step 2, with a row for every state that can occur
- [ ] each state left for a later step, with its reason, as a question to the user
- [ ] the Event type's members, and each navigation lambda
- [ ] every file of step 3, by path
- [ ] the `AppGraph` accessor by name, and each new `@Provides`
- [ ] the entry and its file, with `viewModel {}`, `collectAsStateWithLifecycle` and no Navigator passed to the screen
- [ ] the factory lambda in `ViewModelFactories.kt` and `MainActivity.kt`
- [ ] for a screen with a text field: what scrolls together, and where each message shows
- [ ] each new string, and each `temporary_` string to remove, with what the search found using it
- [ ] each test by name, and that TC3 applies
- [ ] each `@ThemePreviews` preview by name, one per UiState case

## 1. Read the screen

Read the screen's section in `docs/ux/EXPERIENCE.md`: components, state table, exact UI text, accessibility notes.

## 2. Map it

| EXPERIENCE state | UiState case | What it carries | Event or lambda that leaves it |
|---|---|---|---|
| Load error | `FeedUiState.Error` | nothing | `FeedEvent.Retry` |

- One case for each state that can occur. A state marked "cannot occur" gets none. A state such as a dialog or a failed action carries the data still on screen behind it.
- Leaving a state out for a later step is the user's choice: put its row in the table with the reason and ask.
- The Event type holds only what the ViewModel acts on (SL1; REVIEW_LOG 34).
- Each navigation the screen starts is its own lambda (SL1). A move that follows work (publish, delete, log out) is an event first, and the screen calls the lambda once the UiState says the work happened (A3, SL4).
- A text field and everything under it, loading and error states too, scroll as one. A message shows where the user is looking (REVIEW_LOG 53, 55, 56).

## 3. Name the files

Under `app/src/main/java/com/danielfitoussi/swapcard/`:
- `<feature>/<Name>UiState.kt`: the UiState and the Event type.
- `<feature>/<Name>ViewModel.kt`
- `<feature>/<Name>Screen.kt`: replaces the placeholder, and its temporary Event enum goes.
- `<feature>/<Name>States.kt`: only when detekt's `TooManyFunctions` needs the split.
- A repository (interface in `domain/`, implementation in `data/`): only when it does not exist yet. A new method goes on the existing one.
- A use case in `domain/`: wherever A4 requires one, even when the repository exists.
- `app/src/test/java/com/danielfitoussi/swapcard/testing/Fake<Repository>.kt`

Before ordering the slices (build-feature step 3), compare the type names in the placeholder with the new ones; a slice that declares one of them also replaces the placeholder (REVIEW_LOG 38, 41).

## 4. Wire it

- `di/AppGraph.kt`: an accessor for the ViewModel, and a `@Provides` for a new repository (A5).
- `navigation/TabEntries.kt` (tab roots) or `navigation/ListingEntries.kt` (screens above them): an entry composable like `FeedEntry`. Login and Sign up are in `navigation/LoggedOutEntries.kt`. It gets the ViewModel with `viewModel {}`, collects with `collectAsStateWithLifecycle` (A8) and passes the screen the state, `onEvent` and the navigation lambdas, never the Navigator.
- `navigation/ViewModelFactories.kt`: the factory lambda, which `MainActivity.kt` fills in, as for the Feed. In the layers table of `docs/architecture.md`, `navigation/` may import Navigation 3, feature packages and `ui/`, and never imports `data/` (A7).

Three things the Feed does not show. Name them in the plan:
- A ViewModel that needs the key's id or a `SavedStateHandle` uses Metro's `@AssistedFactory`, as in `EditListingViewModel` and `PickCardViewModel`. `AppGraph` exposes the factory.
- The entry files and `ViewModelFactories` grow with every screen. If detekt complains, splitting is a plan change, not a `@Suppress`.
- SL7 applies to the create and edit listing forms (SCR5, SCR8) and to Pick card (SCR6). Name what goes in `SavedStateHandle`.

## 5. Strings

Every UI text of the screen goes into `strings.xml` exactly as EXPERIENCE.md writes it (U3). Sample rows and names are data: they belong in previews and fakes. Before removing a `temporary_` string, search the whole of `app/src/` for it; another placeholder or a preview may use it (REVIEW_LOG 35).

## 6. Tests

`<Name>ViewModelTest.kt` (TC1), named as `build-feature` step 3 says: the check id in lowercase (`c9_2_`, `m6_1_`), or `extra_` for a state with no id. TC3 applies.

## 7. Previews

One `@ThemePreviews` preview for each UiState case (U11), through `PreviewSurface`.

## 8. Hand-off

In the hand-off's gaps section, say what looked odd during the build, even when the tests are green and you think it is acceptable (REVIEW_LOG 36).

For a screen with a text field, the hand-off lists an emulator check: landscape, keyboard open, 200% font.

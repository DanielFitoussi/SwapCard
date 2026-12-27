# Stage 3 fixes (step 3.6): plan

Approved by Daniel on 27.12.2026, with the three extra points at the end of each slice.

Covers T2.1, S2 (the Feed tag), T8.5 and M6 (the row, unchanged in content). Branch `fix/stage-3-fixes`. No new behaviour, dependency or version.

## Where the request needed a change
- **Point 4:** "a form error stays until the user fixes it" is not what the code does. Typing does not clear an error. It stays until the next submit, except two: Profile's empty name (cleared on typing) and Create's "Choose a card" (cleared when a card is chosen). The docs say that.
- **Point 2:** moving composables into `listingtext/` also means its row in `architecture.md` must allow Compose and Material 3.
- **Point 9:** buttons follow the state table, but Content stays the first block in the HTML, so each phone still opens on Content.

## Slice 1: code (UI, stateless)
- New `listingtext/ListingLines.kt` (A7, U1, U3, U11, SL3): `SetAndVersionText`, `ConditionAndPriceText`, `CardLineText` and one `@ThemePreviews` preview.
- `feed/ListingRow.kt`: use two lines and `StatusTag`; remove `TradeTag`, `stateDescription` and `clearAndSetSemantics`. The clickable Card merges the tag's text, so the row stays one item and reads the tag once. The row gets a little shorter. U6, U12.
- `mylistings/OwnListingRow.kt`: use both lines. `listingdetails/ListingDetailsContent.kt`: use the set and version line. Same styles, same spacing.
- `createlisting/CreateListingStates.kt`, `editlisting/EditListingStates.kt`: use `CardLineText`. Same style. The string `edit_fixed_card` is renamed `listing_card_line` in `strings.xml`, same text.
- `docs/ux/EXPERIENCE.md` SCR3: the AssistChip line becomes "Surface (non-clickable tag)".
- Point 3: no code refers to the two deleted tests; `ai-log.md` names one as history, which stays. The `androidTest` dependencies and runner stay.

## Slice 2: docs
- `standards.md` A3 and `decisions/0006`: one-time messages are cleared when shown; form errors as under point 4. No `SharedFlow` or `Channel` either way.
- `architecture.md`: "Planned graph" becomes "Graph"; "(planned)" stays only on data sources and the real implementations (`InMemoryChosenCardStore` exists). Arrows not yet in code are listed in the text, checked against the constructors. Open questions 2 and 3: "before the first Room table (step 4.2)". Layers table: `listingtext/` may import Compose and Material 3.
- `decisions/0003`: add view listing, log in, sign up, save profile.
- `EXPERIENCE.md` screen list, SCR5: also "Create a listing" on SCR7 (Empty).
- `back-button-test.md`: new rows for the real screens, including Version choice, delete from details, save an edit (from both openers), log in, sign up, log out. Process death: expect Log in, then Back closes (until 5.1). Result, date and commit empty.
- `wireframes.html`: SCR5 Restoring, Not restored; SCR6 Loading versions, Versions unreachable, Versions offline; SCR8 Load error; SCR8 Loading shows "Loading listing…". Exact text from EXPERIENCE. The SCR8 header adds C9.
- `navigation.md` section 4: the `BackHandler` in `PickCardScreen.kt` is the one exception, removed in step 4.4 (bottom sheet).

## Slice 3: skills and log
- `navigation3` SKILL.md and recipes section 6 with its Contents line: `@Inject`, `@Assisted`, `@AssistedFactory`, factory in `AppGraph`, `viewModel { }`, as in `EditListingViewModel`; plus the line that `@AssistedInject` needs Metro 0.6.7 or later.
- `new-screen/SKILL.md`: remove the placeholder screens and `temporary_` strings from the description, checklist and steps 3 and 5.
- `new-screen/evals/evals.json`: replace what expects `temporary_` strings and placeholders. The evals are not rerun.
- `review-code/references/checklists.md` N7: no `BackHandler` in a screen; the exception is in `navigation.md`.
- `ai-log.md`: `6dad9dd (PR #26)` on the 3.5 row; new 3.6 row.

## Checks
- No new unit tests: only stateless composables change, so TC3 does not apply.
- detekt: the new file has four short functions, at most three data parameters plus a modifier, no numbers. No running work changes.
- Run: `test`, `assembleDebug`, `lint`, `detekt detektMain detektTest`. Then the reviewer agent once on the whole change.
- On the emulator (Daniel): Feed, My listings, details, Create and Edit listing look right in light and dark and at 200% font; TalkBack reads a Feed row once with its tag; the back-button rows; the new wireframe buttons in a browser.
- `docs/screenshots/feed-*.png` will still show the old chip until they are retaken.

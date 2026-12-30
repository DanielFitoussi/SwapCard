# Review checklists

Cite a rule by its id. This file points to the rules and does not copy them. Only the checks that had no id are written out here: N1 to N7 (the lecture 6 navigation checklist), SC1 to SC4 (scope) and BUG (correctness).

## Navigation (N1 to N7)

Go through all seven when the change touches navigation. Sources: `docs/navigation.md`, the `navigation3` skill.

- **N1** Navigation 3 keys, no string routes. Every destination is a `@Serializable` `NavKey`. No `NavHost`, `NavController`, `composable("...")` or route string, and no `navigation-compose` dependency. Also CLAUDE.md Never-1. See `navigation3` "Ground rules" and "Keys".
- **N2** Keys carry ids, not objects. A key holds a small primitive such as `listingId` (SPEC T3.1, `docs/navigation.md` section 1). A whole `Listing`, JSON, a price or a flag in a key or route fails.
- **N3** Screens get lambdas. No composable takes a `NavController`, a `NavBackStack` or the `Navigator`. It gets lambdas such as `onOpenListing(id)`. See `navigation3` "Back stack" and SL1.
- **N4** No navigation in the body. The stack changes only in an event lambda or in a `LaunchedEffect` keyed on the state that forces the move. See `docs/navigation.md` section 5 "Moves", `navigation3` "Back stack" and SL4.
- **N5** One stack per tab. Listings, My listings and Profile each keep their own back stack. Switching tab does not push a key. See `docs/navigation.md` sections 2 and 4.
- **N6** Dialogs and sheets are state or a key, and Back closes them. In SwapCard a dialog is state in the screen's `UiState` that survives rotation (so not a plain `remember`), and its buttons do what the move table says (`docs/navigation.md` sections 1, 3 and 5). If a dialog is a key, it uses `DialogSceneStrategy`.
- **N7** Matches `docs/navigation.md`. Every key is in section 1, every move in section 3, every back rule in section 4. Nothing the file lacks. A screen the file lacks is also SC1. Back belongs to the navigation, so a screen has no `BackHandler` (lecture 6, slide 47); the one exception is written in `docs/navigation.md` section 4.

## Scope (SC1 to SC4)

Always. Sources: `SPEC.md`, the plan in `docs/plans/`, the request.

- **SC1** Nothing outside `SPEC.md`. Every screen, field and behaviour has a check id in `SPEC.md`, a screen in `docs/ux/EXPERIENCE.md` and, for a screen, a key in `docs/navigation.md`. The "Out of scope" list (F1 to F5, likes, comments, payments) is not in the spec.
- **SC2** Nothing outside the plan. Every changed file is in the plan in `docs/plans/<ids>-*.md`, or the hand-off says it was added. With no plan, say so under Not run.
- **SC3** Nothing outside the request. No unrelated refactor, rename, reformat, deletion or change to another feature.
- **SC4** No dependency, tool or doc edit that nobody asked for. A new library needs the plan or the request, even when it is in the stack. Spec and docs are not edited to match code (`build-feature` step 6). A version outside `gradle/libs.versions.toml` is CLAUDE.md Never-2.

## Correctness (BUG)

Always.

- **BUG** The change does something wrong, crashes or loses data, even when no other rule covers it. Examples: a double tap that opens a screen twice, `first { }` that throws after a delete, a confirm button that does not do what its label says. It is a Blocker. Use it only when you can name the input or action that goes wrong and quote the line. If a more specific id fits (N4 for navigation in the body, K1 for `!!`), use that one.

## Rules that already have ids

Check these in `docs/standards.md`, by group. A group with no line to point at gets no finding.

- **State and screens**: SL1 to SL7, A2, A3, K2.
- **UI**: U1 to U6, U8 to U13.
- **Lifecycle**: L1, L3 to L5.
- **Kotlin**: K1 to K3, K5 to K7.
- **Architecture and data**: A1, A4 to A8, DA1, DA2, D1 to D9. When a Kotlin file changed, every id from A1 to A8, DA1, DA2 and D1 to D9 gets a row in the report's Architecture table.
- **Tests**: TC1 to TC3.

## CLAUDE.md "Never", by position

Cite as "CLAUDE.md Never-N". Prefer the id when one exists: U3 for strings, SC1 for scope.

1. Navigation Compose.
2. A version anywhere except `libs.versions.toml`.
3. Committed `google-services.json`, keystores or API keys.
4. Anything not in `SPEC.md` (prefer SC1).

"Done means" in CLAUDE.md is for the builder. The reviewer checks them by listing what it did not run.

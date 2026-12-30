# SwapCard: navigation

## Sources
Built from `docs/ux/EXPERIENCE.md` (screen map, navigation paragraph, UC1 to UC6), `SPEC.md` (point 3, T3.1, open question 1), `CLAUDE.md` and `docs/standards.md`. UI language: English. Sections 1 to 4 do not depend on a navigation library. Section 5 does, and the library is Navigation 3 (SPEC.md open question 1, answered).

Words used: a key is the value that names a screen. The back stack is the list of screens behind the current one. Push adds a screen. Pop removes the top screen. Replace swaps the top screen. Clear empties the stack first.

`[ASSUMPTION]` tags in this file: 4.

## 1. Keys
One type-safe key per screen. A screen that shows one listing takes only the listing id (T3.1). The id is a `String` because Firebase document ids are strings.

| Screen | Key | Arguments | Type |
|---|---|---|---|
| SCR1 | Login | none | none |
| SCR2 | SignUp | none | none |
| SCR3 | Feed | none | none |
| SCR4 | ListingDetails | listingId | String |
| SCR5 | CreateListing | none | none |
| SCR6 | PickCard | none | none |
| SCR7 | MyListings | none | none |
| SCR8 | EditListing | listingId | String |
| SCR9 | Profile | none | none |

- SCR4 loads the listing by `listingId`. A deleted listing, or a sold listing opened by someone who is not the owner, shows Unavailable (M7.2, S1.2).
- No key carries a card, a version, a price or a flag. SCR5 and SCR6 do not share a ViewModel: each has its own (A2). The card and version chosen on SCR6 go into a create-listing draft in the data layer, a StateFlow that SCR6 writes and SCR5 reads through `ChosenCardStore`, a store of its own and not the listings repository. The draft is cleared when the listing is published or when SCR5 leaves the stack. Nothing is passed through navigation. The draft is in memory, so SCR5's ViewModel also keeps the typed text, condition, Open to trade switch, photo reference and the chosen card's id and version in `SavedStateHandle`, and restores the draft from them after the app is killed (decisions/0007).
- The "published" message is not passed through navigation either. It is state, not an event: the listings repository holds "just published", the MyListings ViewModel (SCR7) puts it in its UiState, and SCR7 reports it as shown so it is cleared (decisions/0006).
- Dialogs (delete, mark as sold) and the SCR6 Version choice, a bottom sheet, are states of their screen. They are not keys.

## 2. Graph

### Start destination
- The start key is Login (SCR1) on every launch. SCR1 shows Checking session (C3.1).
- Saved session is valid and the network is on: replace SCR1 with Feed (SCR3) and clear the stack. The user is not asked to log in (C3.1).
- Saved session and no network: replace SCR1 with Feed (SCR3) and clear the stack. SCR3 shows state Offline with saved listings (C3.1, C11.1).
- Saved session is not valid: stay on SCR1 in state Session ended (C3.2).
- No saved session: stay on SCR1 in state Content (M1.1). With no network, SCR1 shows Offline and no listing (M1.2).
- Every screen except SCR1 and SCR2 is in the logged-in part. The app shows no listing until the session check ends (M1).
- The session ends while the user is logged in: clear every stack and show SCR1 in state Session ended. [ASSUMPTION: no requirement says what happens.]

### Logged-out part
- SCR1 Login and SCR2 SignUp. No navigation bar. SCR2 sits on top of SCR1.
- This part is removed from the back stack when the user logs in or signs up.

### Logged-in part
- Three tabs with a bottom navigation bar: Listings (SCR3), My listings (SCR7), Profile (SCR9).
- Each tab keeps its own back stack. Feed is the home tab.
- The bar shows only on SCR3, SCR7 and SCR9. SCR4, SCR5, SCR6 and SCR8 are full screen and have no bar.
- Because the bar is hidden on full-screen screens, a tab holds only its own screen when the user leaves it. Switching tabs therefore returns to that tab's root screen.
- Log out clears every tab's stack.

### Shape
- Logged out: SCR1, SCR2 (SCR2 on top of SCR1).
- Feed tab: SCR3, then SCR4 or SCR5 on top. SCR6 on top of SCR5.
- My listings tab: SCR7, then SCR4, SCR5 or SCR8 on top. SCR8 can sit on top of SCR4. SCR6 on top of SCR5.
- Profile tab: SCR9.
- There are no deep links, because SPEC.md has none.

## 3. Moves
Stack effect: push, pop, replace, clear, switch tab (the other tab's stack is shown, nothing is pushed), or stay (the screen does not change). "Opener" is the screen that was below the current one. Stay rows cover every tap that changes only the state of its screen.

| # | From | Action | To | Back stack | Source |
|---|---|---|---|---|---|
| 1 | SCR1 | Create account | SCR2 | push | UC1 step 2 |
| 2 | SCR2 | Top bar back arrow | SCR1 | pop | SCR2 Leaves by |
| 3 | SCR2 | Sign up, valid details | SCR3 | clear, then SCR3 is the root of the Feed tab | UC1 step 3 |
| 4 | SCR1 | Log in, valid details | SCR3 | clear, then SCR3 is the root of the Feed tab | UC1 step 9, flow D |
| 5 | SCR1 | Log in, wrong, empty or offline | SCR1 | stay | UC1 flows A, B |
| 6 | SCR2 | Sign up, invalid, used email or offline | SCR2 | stay | UC1 flow C |
| 7 | SCR3 | Profile in the nav bar | SCR9 | switch tab | UC1 step 4 |
| 8 | SCR9 | Change picture, Save, Retry | SCR9 | stay | UC1 step 5, flows E, H |
| 9 | SCR9 | Listings in the nav bar | SCR3 | switch tab | UC1 step 6 |
| 10 | SCR9 | Log out, also offline | SCR1 | clear every stack, then SCR1 is the root | UC1 step 8, flow F |
| 11 | SCR3 | Tap a listing row | SCR4 | push, key carries listingId | UC3 step 3, T3.1 |
| 12 | SCR3 | New listing FAB | SCR5 | push | UC2 step 1 |
| 13 | SCR3 | My listings in the nav bar | SCR7 | switch tab | UC4 step 1 |
| 14 | SCR3 | Scroll, search field, condition chip, Clear search, Clear filter, Retry | SCR3 | stay | UC3 steps 1, 2, flows A, B; UC5 |
| 15 | SCR5 | Choose card, Change card | SCR6 | push | UC2 step 2 |
| 16 | SCR6 | Type a name, tap a result (the version sheet opens), close the sheet, Retry | SCR6 | stay | UC2 steps 3, 4, flows A, B |
| 17 | SCR6 | Use this card | SCR5 | pop, the create-listing state is kept | UC2 step 5 |
| 18 | SCR5 | Add photo, fields, condition, Open to trade, Retry, Publish with an error | SCR5 | stay | UC2 step 6, flows C, D, E |
| 19 | SCR5 | Publish, success | SCR7 | pop SCR5 from the stack it was opened on, then switch to the My listings tab, SCR7 in state Published | UC2 step 7 |
| 20 | SCR7 | Tap a listing title | SCR4 | push, key carries listingId | UC4 flow H step 1 |
| 21 | SCR7 | Edit | SCR8 | push, key carries listingId | UC4 step 2 |
| 22 | SCR7 | Create a listing (Empty) | SCR5 | push | UC4 flow F |
| 23 | SCR7 | Delete, Mark as sold, dialog buttons, Retry | SCR7 | stay | UC4 steps 4, 5, flows E, G, J; UC6 steps 1, 2, flows A, B |
| 24 | SCR7 | Listings in the nav bar | SCR3 | switch tab | UC4 step 6 |
| 25 | SCR8 | Save, success | opener (SCR4 or SCR7) | pop | UC4 step 3 |
| 26 | SCR8 | Change photo, fields, Save with an error | SCR8 | stay | UC4 flows A, B, C |
| 27 | SCR8 | Back to my listings (Sold or Deleted meanwhile) | SCR7 | pop to SCR7 | UC4 flow D |
| 28 | SCR4 | Top bar back arrow | opener (SCR3 or SCR7) | pop | UC3 step 5 |
| 29 | SCR4 | Back to listings (Unavailable) | opener (SCR3 or SCR7) | pop | UC3 flow D |
| 30 | SCR4 | Edit (owner) | SCR8 | push, key carries listingId | UC4 flow H step 2 |
| 31 | SCR4 | Delete in the dialog, success | SCR7 | pop to SCR7 | UC4 flow H step 2 |
| 32 | SCR4 | Retry, Mark as sold, Delete, dialog Cancel, failed delete | SCR4 | stay | UC3 flow G; UC4 flow H; UC6 flow C |
| 33 | SCR5, SCR6, SCR8 | Top bar close or back arrow | opener | pop, same as system Back (section 4). While the SCR6 version sheet is open it covers the arrow, and a tap there only closes the sheet. | screen sections |
| 34 | SCR3, SCR7, SCR9 | Any other item in the nav bar | that tab's root | switch tab | nav bar; no use case taps this pair |

Not a tap: app launch (section 2, start destination) and the second phone in UC2 step 8 and UC6 step 3.

## 4. Back
Back means the system Back gesture or button. A top bar arrow does the same.

| Screen | System Back does |
|---|---|
| SCR1 | Exits the app. It is the root. |
| SCR2 | Pops to SCR1. |
| SCR3 | Exits the app. It is the root of the home tab. |
| SCR4 | Pops to the opener (SCR3 or SCR7). |
| SCR5 | Pops to the opener (SCR3 or SCR7). The form is discarded without asking. [ASSUMPTION: v1 does not ask before discarding.] The create-listing state is dropped. |
| SCR6 | With the version sheet open: closes the sheet and stays on SCR6, on the same results. Otherwise: pops to SCR5 and the input stays. |
| SCR7 | Switches to the Listings tab and shows SCR3. |
| SCR8 | Pops to the opener (SCR4 or SCR7). Unsaved changes are discarded without asking, as on SCR5. [ASSUMPTION: v1 does not ask before discarding.] |
| SCR9 | Switches to the Listings tab and shows SCR3. |
| Any dialog | Closes the dialog like Cancel. [ASSUMPTION: the standard dialog behaviour.] |

Back belongs to the navigation: the `Navigator` applies these rules, and a screen has no `BackHandler` (lecture 6, slide 47; ArchitectureTest checks it). A dialog and the SCR6 version sheet each open in a window of their own. While one is open, that window answers Back and the screen's state closes it; `NavDisplay` gets Back again once it is closed.

Three rules hold everywhere:
- After log out, SCR1 is the only screen. Back exits the app and never shows a listing (C4.2). This also holds offline (C4.3), because the stack is cleared before anything is loaded.
- After log in or sign up, SCR3 is the only screen on the stack. Back never returns to SCR1 or SCR2.
- After publishing, SCR5 and SCR6 are not on any stack. Back from SCR7 goes to SCR3, never to SCR5.

## 5. Library: Navigation 3
Status: SPEC.md open question 1 is answered: Navigation 3 (library 1.2.x). This section is checked against the Navigation 3 guide and the nav3-recipes repo at tag 1.2.0. The code is in the navigation3 skill; this section says what the app needs from the library.

- Keys: each key in section 1 is a `@Serializable` type that implements `NavKey`. Keys without arguments are `data object`s. `ListingDetails` and `EditListing` are data classes with `listingId: String`.
- Back stacks: one `NavBackStack` from `rememberNavBackStack` per tab, and one for the logged-out part. A state holder keeps them and the current tab, saved with `rememberSerializable`, not `rememberSaveable`. A `Navigator` changes them. Screens only get lambdas.
- Display: one `NavDisplay(entries = ..., onBack = ...)` shows both the logged-out stack and the tabs, with the entries built per stack by `rememberDecoratedNavEntries`. The Scaffold shows the bar only when the top key is Feed, MyListings or Profile.
- Start and session: the logged-out stack starts at Login. A valid session clears it and shows the Feed tab (rows 3, 4).
- Moves: push is `add`. Pop is `removeLastOrNull`. Clear is `clear()` then `add(root)` on the same stack, never a new list. Tab switching changes the current tab. The stack changes only in an event lambda or a `LaunchedEffect`, never in a composable's body.
- Back: `onBack` calls the `Navigator`, which applies the section 4 rules, including SCR7 and SCR9 going to SCR3.
- ViewModels: one per screen (A2), scoped to its entry. This needs `rememberViewModelStoreNavEntryDecorator()` in `entryDecorators`, after `rememberSaveableStateHolderNavEntryDecorator()`. Without it, `viewModel()` is scoped to the Activity.
- Create-listing draft: SCR5 and SCR6 do not share a ViewModel (section 1). SCR5's ViewModel clears the draft in `onCleared()`, which runs when SCR5 is popped. After process death it restores the draft from its `SavedStateHandle` (section 1).
- Published message: the listings repository holds "just published" as state. The MyListings ViewModel puts it in its UiState, SCR7 shows the Published snackbar and sends an event that it was shown. No `SharedFlow`, `Channel`, navigation argument or result is involved.
- Session end: the state holder clears every stack and shows Login in state Session ended (section 2).
- Dependency injection: an entry's ViewModel that needs the key's id uses Metro assisted injection (`@Assisted`, `@AssistedFactory`). The entry creates it with `viewModel { }` from the factory, so no extra dependency is needed.
- Dialogs and the SCR6 version sheet are state in the screen's UiState, not entries. The sheet is restored after process death from the ViewModel's `SavedStateHandle` (SL7), so it needs no key for that.
- Same key on two stacks: a tab returns to its root when the user leaves it (section 2), so the same `ListingDetails` key is never on two stacks at once. Keep it that way.
- Dependencies: `navigation3-runtime`, `navigation3-ui`, `lifecycle-viewmodel-navigation3`, the kotlinx-serialization plugin, and `compileSdk` 36 or higher. Versions only in `gradle/libs.versions.toml`.
- Code location: keys and the navigation state live in one `navigation/` package (A7).

## Open questions
None.

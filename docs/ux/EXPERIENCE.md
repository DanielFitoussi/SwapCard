# SwapCard: experience

## Sources
Built from `docs/PRD.md` (16.12.2026), `SPEC.md`, `CLAUDE.md` and `docs/standards.md`. UI language: English, from the line `UI language: English.` in CLAUDE.md. Date: 2026-12-17. Colours are defined only in DESIGN.md; this file names roles.

`[ASSUMPTION]` tags in this file: 2.

### Decisions by the user (2026-12-17)
These answer the PRD gaps listed in SPEC.md open question 3. SPEC.md and the PRD are not edited by this skill.

1. Sign-up asks for name, email and password (SCR2).
2. Other users see the seller's name and picture on the listing details screen (SCR4), above the contact details.
3. A sold listing cannot be edited, but the owner can still delete it (SCR4, SCR7, SCR8).
4. Search matches the start of a card name, ignoring case (SCR3).

## Accessibility floor
These four rules hold on every screen. Each screen section adds only what is specific to it.

- Touch targets are at least 48dp in both directions.
- Every image and every icon-only button has a content description. Decorative images say they are decorative.
- At 200% font size no text is clipped or overlaps, and nothing needed to act is pushed off screen. Lists scroll and rows grow.
- Contrast is at least 4.5:1 for body text and 3:1 for large text and icons, in light and dark. The ratios are in DESIGN.md.

## Official card image
The same on SCR3, SCR4, SCR6 and SCR7 (user decision, 2026-12-30). SCR3, SCR6 and SCR7 show it as a small thumbnail, SCR4 large.

- Loading: an empty box in surfaceVariant, the size of the image, so nothing moves when the image arrives.
- Error (no network and not saved on the phone, or the image source fails): the same box with a card icon.
- No image (the card source has none for this card): the same box with the card icon.
- There is no text and no Retry. A failed image is asked for again when the screen reopens.
- The content description is the same in every state: the card name on a thumbnail, "Official image of Charizard" on SCR4.

## Screen map

| Screen | Name | Serves (requirement ids) | Use cases | Reached from |
|---|---|---|---|---|
| SCR1 | Log in | C2, C3, M1 | UC1 | App launch with no valid session; after log out from SCR9 |
| SCR2 | Sign up | C1 | UC1 | Create account on SCR1 |
| SCR3 | Feed | M6, C9, C10, C11, S3, S4, S2, T3.1, T4.1, T5.1, T5.2, T5.3, T5.4 | UC1, UC2, UC3, UC4, UC5, UC6 | After log in or sign up; Listings in the nav bar; back from SCR4 |
| SCR4 | Listing details | M7, M8, C9, C8, S2, S1, C7, T3.1, T4.1 | UC3, UC4, UC6 | Tap a listing on SCR3; tap a listing title on SCR7 |
| SCR5 | Create listing | M4, M5, M3, S2, T5.1 | UC2 | FAB on SCR3; Create a listing on SCR7 (Empty) |
| SCR6 | Pick card and version | M2, M3, C9, T4.1 | UC2 | Choose card on SCR5 |
| SCR7 | My listings | C5, C7, S1, C9, C11, T4.1, T5.2, T5.3 | UC2, UC4, UC6 | My listings in the nav bar; after publishing on SCR5 |
| SCR8 | Edit listing | C6, S2, C9 | UC4 | Edit on SCR4 or SCR7 (owner, active listing) |
| SCR9 | Profile | C8, C4, C9, T4.1 | UC1 | Profile in the nav bar |

Navigation: a bottom NavigationBar with Listings (SCR3), My listings (SCR7) and Profile (SCR9) shows on those three screens. SCR1 and SCR2 form the logged-out part and have no bar. SCR4, SCR5, SCR6 and SCR8 are full-screen with a back or close arrow; a FAB on SCR3 opens SCR5. Back returns to the previous screen; after log out, back never returns to a listing (C4.2). Delete is an AlertDialog on SCR4 and SCR7.

## Use cases

### UC1. Join   [existing]
Actor: a new collector with no account
Serves: C1, C2, C3, C4, C8, M1, C9
Starts on: SCR1
Precondition: signed out, online

Main flow
1. User opens the app on SCR1 in state Content (M1.1).
2. User taps Create account on SCR1 Content; now SCR2 in state Content.
3. User enters name, email and password and taps Sign up on SCR2; SCR2 shows Creating account, then SCR3 in state Content (C1.1).
4. User taps Profile in the nav bar on SCR3; now SCR9 in state Loading, then Content (C9.1).
5. User changes picture and name and taps Save on SCR9; SCR9 shows Saving, then Content with the new values (C8.1).
6. User taps Listings in the nav bar on SCR9; now SCR3 in state Content.
7. User reopens the app: SCR1 in state Checking session, then SCR3 Content with no login (C3.1).
8. User opens Profile again and taps Log out on SCR9; now SCR1 in state Content. Back shows no listing (C4.1, C4.2).
9. User enters the details and taps Log in on SCR1; SCR1 shows Logging in, then SCR3 in state Content (C2.1).

Alternative flow A: wrong details, from step 9
1. SCR1 shows state Wrong details (C2.2), or Invalid input if a field is empty. The user retypes and taps Log in.
Ends: at step 9

Alternative flow B: log-in with no network (precondition changes: offline), from step 9
1. User taps Log in on SCR1 with no network; SCR1 shows state Offline (C2.3).
Ends: at step 9 when the network returns

Alternative flow C: invalid or used sign-up details, from step 3
1. User taps Sign up on SCR2 with bad details; SCR2 shows state Invalid details (C1.2) or Email already used (C1.3), or Offline when there is no network.
2. User corrects the fields and taps Sign up.
Ends: at step 3

Alternative flow D: saved session no longer valid, from step 7
1. User reopens the app; SCR1 shows state Session ended (C3.2).
2. User logs in as in step 9.
Ends: on SCR3 Content

Alternative flow E: profile save refused, from step 5
1. User taps Save with an empty name; SCR9 shows state Empty name (C8.2).
2. Or the save fails; SCR9 shows state Save failed (C8.3). Old values stay.
Ends: at step 5

Alternative flow F: log out with no network (precondition changes: offline), from step 8
1. User taps Log out on SCR9 in state Offline; the user is still logged out and SCR1 shows state Content (C4.3).
Ends: on SCR1 Content

Alternative flow H: profile cannot load, from step 4
1. SCR9 shows state Load error (C9.2). User taps Retry on SCR9.
Ends: at step 4

Alternative flow G: open the app logged out with no network (precondition changes: offline), from step 1
1. SCR1 shows state Offline and no listing, not even one loaded earlier (M1.2).
Ends: on SCR1 Offline

### UC2. Sell or offer a card   [existing]
Actor: a seller with a card to sell or swap
Serves: M2, M3, M4, M5, M6, S2, T5.1, C9
Starts on: SCR3
Precondition: signed in, online

Main flow
1. User taps the New listing FAB on SCR3 in state Content; now SCR5 in state Content.
2. User taps Choose card on SCR5; now SCR6 in state Empty.
3. User types a card name; SCR6 shows Searching, then Content (results) (M2.1, C9.1).
4. User taps a result on SCR6; now SCR6 in state Version choice, offering only the versions the source lists (M3.1).
5. User chooses a version and taps Use this card on SCR6; now SCR5 in state Card chosen.
6. User adds a photo, chooses a condition, enters price, description and contact details, and may switch on Open to trade (S2.1).
7. User taps Publish on SCR5; SCR5 shows Publishing, then SCR7 in state Published (M4.1).
8. On a second phone SCR3 in state Content shows the new listing first (M6.1, M6.2, T5.1).

Alternative flow A: no matching card, from step 3
1. SCR6 shows state No match (M2.2). There is no way to type a card in (M2.3).
Ends: at step 3

Alternative flow B: card source unreachable while searching (precondition changes), from step 3
1. SCR6 shows state Card source unreachable, or Offline when there is no network.
2. User taps Retry on SCR6.
Ends: at step 3

Alternative flow C: card source unreachable at publish (precondition changes), from step 7
1. SCR5 shows state Card source unreachable; publishing is blocked and the input stays (M5.1).
2. User taps Retry on SCR5; SCR5 shows Publishing, then SCR7 Published without retyping (M5.2).
Ends: on SCR7 Published

Alternative flow D: invalid input, from step 7
1. SCR5 shows state Missing field (M4.3), No card or version (M3.2) or Invalid price (M4.4). Nothing is published and the input stays.
2. User corrects the field and taps Publish.
Ends: at step 7

Alternative flow E: publish with no network (precondition changes: offline), from step 7
1. SCR5 shows state Offline (M4.5). Nothing is published; the input stays.
Ends: at step 7

Alternative flow F: second user refreshes with no network (precondition changes: offline), from step 8
1. SCR3 shows state Offline with saved listings; earlier listings stay and the app says so (M6.3).
Ends: on SCR3 Offline with saved listings

Alternative flow G: more results than one page, from step 3
1. User scrolls near the end of the results on SCR6; state Loading more, then Content (results) with more cards (C9.1).
2. When loading more fails, SCR6 shows state Load more failed; the shown results stay (C9.2). User taps Retry.
Ends: at step 4

### UC3. Find a card   [existing]
Actor: a buyer wanting a specific card
Serves: C9, C10, C11, M6, M7, M8, C8, T3.1, T4.1, T5.2, T5.3, T5.4
Starts on: SCR3
Precondition: signed in, online

Main flow
1. User opens the Feed on SCR3; state Loading, then Content (C9.1, T4.1).
2. User scrolls near the end of SCR3; state Loading more, then Content with older listings (C10.1, T5.4).
3. User taps a listing on SCR3; now SCR4 in state Loading, then Content (T3.1).
4. User reads the seller name and picture, the asking price beside the TCGplayer market price (M8.1) and the contact details on SCR4 Content (M7.1).
5. User contacts the seller outside the app, then taps the back arrow on SCR4; now SCR3 in state Content.

Alternative flow A: loading fails, from step 1
1. SCR3 shows state Load error (C9.2). User taps Retry on SCR3.
Ends: at step 1

Alternative flow B: loading more fails, from step 2
1. SCR3 shows state Load more failed; shown listings stay (C10.2). User taps Retry.
Ends: at step 2

Alternative flow C: no network (precondition changes: offline), from step 1
1. SCR3 shows state Offline with saved listings and their images (C11.1, T5.2, T5.3), or Offline with nothing saved (C11.2).
Ends: on SCR3

Alternative flow D: listing deleted meanwhile, from step 3
1. SCR4 shows state Unavailable (M7.2). User taps Back to listings; now SCR3 Content.
Ends: on SCR3 Content

Alternative flow E: no market price, from step 4
1. SCR4 shows state No market price (M8.2).
Ends: at step 5

Alternative flow F: card source unreachable (precondition changes), from step 4
1. SCR4 shows state Loading market price, then Market price unavailable (M8.3).
Ends: at step 5

Alternative flow H: no listings exist yet, from step 1
1. SCR3 shows state Empty.
Ends: on SCR3 Empty

Alternative flow G: listing cannot load, from step 3
1. SCR4 shows state Load error, or Offline with nothing saved. User taps Retry.
Ends: at step 3

### UC4. Manage my listings   [existing]
Actor: a seller whose listing needs a change
Serves: C5, C6, C7, S2, C11, T4.1, T5.2, T5.3
Starts on: SCR3
Precondition: signed in, online

Main flow
1. User taps My listings in the nav bar on SCR3; now SCR7 in state Loading, then Content (C5.1).
2. User taps Edit on an active listing on SCR7; now SCR8 in state Loading, then Content (C9.1).
3. User changes the text, photo or Open to trade and taps Save on SCR8; SCR8 shows Saving, then the screen that opened it, here SCR7 Content, with the changes (C6.1, S2.2).
4. User taps Delete on a listing on SCR7; now SCR7 in state Confirm delete.
5. User taps Delete in the dialog; now SCR7 in state Content without that listing (C7.1).
6. User taps Listings in the nav bar on SCR7; now SCR3 in state Content, where the deleted listing no longer shows.

Alternative flow A: incomplete or invalid edit, from step 3
1. SCR8 shows state Incomplete (C6.3) or Invalid price. The old listing stays.
Ends: at step 3

Alternative flow B: save with no network (precondition changes: offline), from step 3
1. SCR8 shows state Offline; the old listing stays and buyers still see the old open-to-trade value (C6.2, S2.3).
Ends: at step 3

Alternative flow C: save refused, from step 3
1. SCR8 shows state Save failed; the old listing stays.
Ends: at step 3

Alternative flow D: listing sold or deleted on another device, from step 2
1. SCR8 shows state Sold meanwhile or Deleted meanwhile. User taps Back to my listings; now SCR7 Content.
Ends: on SCR7 Content

Alternative flow E: delete with no network (precondition changes: offline), from step 5
1. SCR7 shows state Delete failed; the listing stays (C7.2).
Ends: on SCR7 Content

Alternative flow F: nothing posted, from step 1
1. SCR7 shows state Empty (C5.2). User taps Create a listing; now SCR5 Content (UC2 starts).
Ends: on SCR5 Content

Alternative flow G: cancel the dialog, from step 4
1. User taps Cancel in the dialog; now SCR7 Content.
Ends: on SCR7 Content

Alternative flow H: manage from the details screen, from step 1
1. User taps a listing title on SCR7; now SCR4 in state Owner view.
2. User taps Edit (SCR8) or Delete (SCR4 Confirm delete). In the dialog, Delete goes to SCR7 Content [ASSUMPTION: after a delete the user returns to My listings], Cancel returns to Owner view.
3. With no network SCR4 shows state Delete failed (C7.2).
Ends: on SCR7 Content

Alternative flow J: no network or loading fails (precondition changes: offline), from step 1
1. SCR7 shows state Offline with saved listings (C11.1) or Offline with nothing saved (C11.2).
2. If loading fails, SCR7 shows state Load error (C9.2) and the user taps Retry.
Ends: on SCR7

Alternative flow I: another user's listing, from step 1
1. On SCR4 in state Content (not the owner) there is no Edit and no Delete (C6.4, C7.3).
Ends: on SCR4 Content

### UC5. Narrow the feed   [(new)]
Actor: a buyer looking for one card or one condition
Serves: S3, S4
Starts on: SCR3
Precondition: signed in, online

Main flow
1. User types the start of a card name in the search field on SCR3 in state Content; now SCR3 in state Search results, matching the start of the name and ignoring case (S3.1).
2. User taps a condition chip, for example Near Mint, on SCR3; now SCR3 in state Filtered by condition (S4.1).

Alternative flow A: search matches nothing, from step 1
1. SCR3 shows state No search results (S3.2). User taps Clear search; now SCR3 Content.
Ends: on SCR3 Content

Alternative flow B: no listing in that condition, from step 2
1. SCR3 shows state No filter results (S4.2). User taps Clear filter; now SCR3 Content.
Ends: on SCR3 Content

### UC6. Mark a listing as sold   [(new)]
Actor: a seller whose card is sold
Serves: S1
Starts on: SCR7
Precondition: signed in, online

Main flow
1. User taps Mark as sold on an active listing on SCR7 in state Content; now SCR7 in state Confirm mark as sold.
2. User taps Mark as sold in the dialog; now SCR7 in state Content where the listing shows Sold and has no Edit (S1.1).
3. On a second phone SCR3 in state Content no longer lists it (S1.2).

Alternative flow A: no network (precondition changes: offline), from step 2
1. SCR7 shows state Mark as sold failed; the listing stays unsold (S1.3).
Ends: on SCR7 Content

Alternative flow B: cancel, from step 1
1. User taps Cancel; now SCR7 Content.
Ends: on SCR7 Content

Alternative flow C: from the details screen, from step 1
1. User opens the listing (SCR4 Owner view) and taps Mark as sold; SCR4 shows Confirm mark as sold, then Sold (owner), or Mark as sold failed with no network (S1.3).
Ends: on SCR4 Sold (owner)

Alternative flow D: another user's listing, from step 1
1. SCR4 in state Content (not the owner) has no Mark as sold (S1.4).
Ends: on SCR4 Content

## Screens

### SCR1. Log in
Serves: C2, C3, M1
Use cases: UC1
Purpose: Let a registered user log in, and keep logged-out users away from listings.

Components
- Scaffold: Screen frame, no top app bar and no navigation bar (full-screen sign-in).
- OutlinedTextField: Email and Password fields; the password field hides its text.
- Button: Primary action Log in.
- TextButton: Create account, leads to SCR2.
- CircularProgressIndicator: Session check and log-in wait.
- Card: Inline message area for errors, using the errorContainer role.

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Content | No saved session, or after log out (M1.1). | Title: "Log in to SwapCard"<br>Email field label: "Email"<br>Password field label: "Password"<br>Button: "Log in"<br>Button: "Create account" | OutlinedTextField, Button, TextButton | Log in goes to SCR3; Create account goes to SCR2. |
| Checking session | App launch with a saved session (C3.1). | Loading text: "Checking your session…" | CircularProgressIndicator | Valid session goes to SCR3 Content; invalid session goes to Session ended. |
| Logging in | After tapping Log in, while Firebase answers. | Email field label: "Email"<br>Password field label: "Password"<br>Loading text: "Logging in…" | CircularProgressIndicator | Success goes to SCR3; failure goes to Wrong details or Offline. |
| Empty | Cannot occur | cannot occur: nothing is listed on this screen | cannot occur | none |
| Wrong details | Email or password is wrong (C2.2). | Message: "Wrong email or password."<br>Email field label: "Email"<br>Password field label: "Password"<br>Button: "Log in" | Card (errorContainer), OutlinedTextField, Button | The user retypes and taps Log in. |
| Invalid input | Email or password field is empty. | Message: "Enter your email and your password."<br>Email field label: "Email"<br>Password field label: "Password"<br>Button: "Log in" | Card (errorContainer), OutlinedTextField, Button | The user fills the field and taps Log in. |
| Offline | No network when logging in (C2.3), or logged out with no network on launch (M1.2). | Message: "No network. Connect to log in."<br>Button: "Log in" | Card (errorContainer), Button | The user connects and taps Log in. No listing is ever shown here. |
| Session ended | The saved session is no longer valid (C3.2). | Message: "Your session has ended. Log in again."<br>Email field label: "Email"<br>Password field label: "Password"<br>Button: "Log in" | Card (errorContainer), OutlinedTextField, Button | The user logs in again. |
| Permission denied | Cannot occur | cannot occur: this screen asks for no permission | cannot occur | none |

Accessibility notes
- The password field has a show/hide icon button with the content description "Show password", and "Hide password" while the password shows.
- Error messages are announced when they appear (live region).

### SCR2. Sign up
Serves: C1
Use cases: UC1
Purpose: Create a new account from a name, an email and a password.

Components
- Scaffold: Screen frame.
- TopAppBar: Title Sign up with a back arrow.
- OutlinedTextField: Name, Email and Password fields.
- Button: Primary action Sign up.
- CircularProgressIndicator: Account creation wait.
- Card: Inline error message using the errorContainer role.

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Content | The user opened the sign-up form. | Name field label: "Name"<br>Email field label: "Email"<br>Password field label: "Password"<br>Button: "Sign up" | OutlinedTextField, Button | Sign up goes to SCR3; back arrow goes to SCR1. |
| Creating account | After tapping Sign up, while Firebase answers. | Loading text: "Creating your account…" | CircularProgressIndicator | Success goes to SCR3; failure goes to an error state. |
| Empty | Cannot occur | cannot occur: nothing is listed on this screen | cannot occur | none |
| Invalid details | A field is empty, the email is not valid or the password is too short (C1.2). [ASSUMPTION: the 6-character minimum is the Firebase default] | Message: "Check your details. Enter a name, a valid email and a password of at least 6 characters."<br>Button: "Sign up" | Card (errorContainer), Button | The user corrects the fields and taps Sign up. |
| Email already used | The email belongs to an existing account (C1.3). | Message: "This email is already used. Log in instead."<br>Button: "Sign up" | Card (errorContainer), Button | The user changes the email, or goes back to SCR1. |
| Offline | No network when signing up. | Message: "No network. Connect to sign up."<br>Button: "Sign up" | Card (errorContainer), Button | The user connects and taps Sign up. |
| Permission denied | Cannot occur | cannot occur: this screen asks for no permission | cannot occur | none |

Accessibility notes
- Each field has a visible label that stays above the input; errors are announced when they appear.
- The password field has a show/hide icon button with the content description "Show password", and "Hide password" while the password shows.
- The back arrow has the content description "Back".

### SCR3. Feed
Serves: M6, C9, C10, C11, S3, S4, S2, T3.1, T4.1, T5.1, T5.2, T5.3, T5.4
Use cases: UC1, UC2, UC3, UC4, UC5, UC6
Purpose: Show other users' listings, newest first, with search by card name and filter by condition.

Components
- Scaffold: Screen frame holding app bar, content, FAB and navigation bar.
- TopAppBar: Title Listings.
- NavigationBar: Listings, My listings, Profile.
- OutlinedTextField: Search by the start of a card name.
- FilterChip: One chip per condition, one selected at most.
- Card: One listing row with the official card image, card, set, version, condition and price.
- Surface (non-clickable tag): The Open to trade tag on a row. A status is information, not an action.
- FloatingActionButton: Start a new listing (opens SCR5).
- CircularProgressIndicator: First load and load more.

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Content | Listings loaded, no search, no filter (M6.1, M6.2, T5.1). | Search field hint: "Search card name"<br>Condition chips: "Near Mint", "Lightly Played", "Moderately Played", "Heavily Played", "Damaged"<br>Sample row: "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Open to trade"<br>Sample row: "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>FAB content description: "New listing" | Card list, OutlinedTextField, FilterChip, FAB | Tap a row to open SCR4; tap a chip to filter; tap the FAB to open SCR5; scroll near the end to load more. |
| Search results | The user typed the start of a card name (S3.1). | Search field hint: "Search card name"<br>Typed text: "Char"<br>Condition chips: "Near Mint", "Lightly Played", "Moderately Played", "Heavily Played", "Damaged"<br>Sample row: "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Open to trade"<br>FAB content description: "New listing" | Card list, OutlinedTextField | Clear the field to return to Content. |
| Filtered by condition | The user chose a condition chip (S4.1). | Search field hint: "Search card name"<br>Condition chips: "Near Mint", "Lightly Played", "Moderately Played", "Heavily Played", "Damaged"<br>Selected chip: "Near Mint"<br>Sample row: "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Open to trade"<br>FAB content description: "New listing" | Card list, FilterChip | Tap the chip again to clear the filter. |
| Loading | First load on a slow network (C9.1, T4.1). | Loading text: "Loading listings…" | CircularProgressIndicator | Listings arrive (Content) or loading fails (Load error). |
| Empty | No listings exist yet. | Title: "No listings yet"<br>Text: "Listings from other collectors will show here." | Text in a Card | A listing is published by another user and the user pulls to refresh. |
| No search results | The search matches no listing (S3.2). | Search field hint: "Search card name"<br>Typed text: "Zzz"<br>Condition chips: "Near Mint", "Lightly Played", "Moderately Played", "Heavily Played", "Damaged"<br>Text: "No listings match your search."<br>Button: "Clear search" | OutlinedTextField, Button | Clear search returns to Content. |
| No filter results | No listing has the chosen condition (S4.2). | Search field hint: "Search card name"<br>Condition chips: "Near Mint", "Lightly Played", "Moderately Played", "Heavily Played", "Damaged"<br>Selected chip: "Damaged"<br>Text: "No listings in this condition."<br>Button: "Clear filter" | FilterChip, Button | Clear filter returns to Content. |
| Load error | Loading the first batch failed (C9.2). | Message: "Could not load listings."<br>Button: "Retry" | Card (errorContainer), Button | Retry loads again. |
| Loading more | The user scrolled near the end (C10.1, T5.4). | Sample row: "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Open to trade"<br>Sample row: "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>Loading text: "Loading more…" | Card list, CircularProgressIndicator | Older listings are added (Content). |
| Load more failed | Loading the next batch failed; shown listings stay (C10.2). | Sample row: "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Open to trade"<br>Sample row: "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>Message: "Could not load more listings."<br>Button: "Retry" | Card list, Card (errorContainer), Button | Retry loads the next batch. |
| Offline with saved listings | No network on open or on refresh, and listings were loaded before (C11.1, M6.3, T5.2, T5.3). | Message: "You are offline. Showing saved listings."<br>Sample row: "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Open to trade"<br>Sample row: "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50" | Card (errorContainer), Card list | The network returns and the user refreshes. |
| Offline with nothing saved | No network and nothing was loaded before (C11.2). | Title: "No network"<br>Text: "No saved listings yet. Connect to the network to load listings." | Text in a Card | The network returns and the user refreshes. |
| Permission denied | Cannot occur | cannot occur: reading listings needs no permission | cannot occur | none |

Accessibility notes
- Each listing row is one 48dp-or-taller touch target and reads as one item: card, set, version, condition, price, tag. Its thumbnail has the card name as content description.
- The FAB has the content description "New listing".
- Chips wrap to the next line at 200% font size instead of scrolling sideways.
- Search matches the start of a card name and ignores case (user decision).

### SCR4. Listing details
Serves: M7, M8, C9, C8, S2, S1, C7, T3.1, T4.1
Use cases: UC3, UC4, UC6
Purpose: Show every detail of one listing with the asking price beside the market price, and the owner's actions.

Components
- Scaffold: Screen frame with a scrolling column.
- TopAppBar: Title Listing with a back arrow.
- Card: Seller row and price block.
- Surface (non-clickable tag): The Open to trade and Sold tags. A status is information, not an action.
- Button / OutlinedButton / TextButton: Edit, Mark as sold and Delete, shown to the owner only.
- AlertDialog: Confirm delete and confirm mark as sold.
- CircularProgressIndicator: Listing load and market price load.
- Snackbar: Delete or mark-as-sold failed.

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Content | A buyer opens another user's listing (M7.1, M8.1). | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "$98.40"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr" | Card, Surface (non-clickable tag) | Back arrow returns to SCR3. |
| Owner view | The owner opens their own active listing. | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "$98.40"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete" | Card, Button, OutlinedButton, TextButton | Edit goes to SCR8; Mark as sold and Delete open a dialog. |
| Sold (owner) | The owner opens their own sold listing (S1.1). | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Sold"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "$98.40"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr"<br>Button: "Delete" | Card, Surface (non-clickable tag), TextButton | Delete opens the dialog; there is no Edit. |
| Loading | The listing is being loaded (C9.1). | Loading text: "Loading listing…" | CircularProgressIndicator | The listing arrives (Content) or loading fails (Load error). |
| Loading market price | Details are shown while the market price loads. | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Loading text: "Loading market price…"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr" | Card, CircularProgressIndicator | The price arrives, or Market price unavailable. |
| Empty | Cannot occur | cannot occur: a listing always has details | cannot occur | none |
| Load error | Loading the listing failed (C9.2). | Message: "Could not load this listing."<br>Button: "Retry" | Card (errorContainer), Button | Retry loads again. |
| Unavailable | The listing was deleted meanwhile (M7.2), or it was sold and the viewer is not the owner (S1.2). | Title: "This listing is no longer available"<br>Button: "Back to listings" | Text in a Card, Button | Back to listings pops to the screen that opened SCR4 (SCR3 or SCR7). |
| No market price | TCGplayer has no price for this version (M8.2). | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "No market price"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr" | Card | Back arrow. |
| Market price unavailable | The card source is unreachable (M8.3). | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "Market price unavailable"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr" | Card | Back arrow, or reopen the listing. |
| Offline with saved details | No network and the listing was loaded before (C11.1). | Message: "You are offline. Showing saved details."<br>Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "Market price unavailable"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr" | Card (errorContainer), Card | The network returns and the user reopens the listing. |
| Offline with nothing saved | No network and the listing was never loaded. | Title: "No network"<br>Text: "This listing was not saved on this phone. Connect to the network and open it again." | Text in a Card | Back arrow. |
| Confirm delete | The owner tapped Delete (C7.1). | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "$98.40"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Dialog title: "Delete this listing?"<br>Dialog text: "It disappears for everyone. This cannot be undone."<br>Dialog buttons: "Delete", "Cancel" | AlertDialog | Delete goes to SCR7 Content; Cancel returns to Owner view. |
| Confirm mark as sold | The owner tapped Mark as sold (S1.1). | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "$98.40"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Dialog title: "Mark as sold?"<br>Dialog text: "It disappears from other users' listings. This cannot be undone."<br>Dialog buttons: "Mark as sold", "Cancel" | AlertDialog | Mark as sold goes to Sold (owner); Cancel returns to Owner view. |
| Delete failed | Offline or the server refused the delete (C7.2). | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "$98.40"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Snackbar: "No network. The listing was not deleted." | Snackbar | The user taps Delete again later. |
| Mark as sold failed | Offline or the server refused (S1.3). | Content description: "Official image of Charizard"<br>Content description: "Seller photo of Charizard"<br>Card: "Charizard"<br>Set and version: "Base Set · Holo"<br>Tag: "Open to trade"<br>Condition: "Condition: Near Mint"<br>Asking price: "Asking price: $120.00"<br>Market price label: "Market price (TCGplayer)"<br>Market price: "$98.40"<br>Description: "Light edge wear, no creases."<br>Content description: "Picture of Alex Rivera, the seller"<br>Seller name: "Alex Rivera"<br>Contact details: "Contact details: Discord alexr"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Snackbar: "No network. The listing was not marked as sold." | Snackbar | The user taps Mark as sold again later. |
| Permission denied | Cannot occur | cannot occur: this screen asks for no permission | cannot occur | none |

Accessibility notes
- Both images and the seller picture have content descriptions; the market price is read with its label.
- The seller picture and name sit directly above the contact details in every state. Contact details are plain selectable text. The login email is never shown (M7.3).
- The Sold tag uses surfaceContainerHighest with onSurfaceVariant, so it differs from Open to trade (tertiaryContainer).
- Edit, Mark as sold and Delete exist only for the owner (C6.4, C7.3, S1.4); a sold listing has no Edit (user decision).

### SCR5. Create listing
Serves: M4, M5, M3, S2, T5.1
Use cases: UC2
Purpose: Collect photo, condition, price, description and contact details for the chosen card and publish.

Components
- Scaffold: Screen frame with a scrolling form.
- TopAppBar: Title New listing with a close arrow.
- OutlinedButton: Choose card and Add photo.
- ExposedDropdownMenuBox: Condition: Near Mint, Lightly Played, Moderately Played, Heavily Played, Damaged.
- OutlinedTextField: Price in USD, description, contact details.
- Switch: Open to trade.
- Button: Publish.
- Card: Inline error messages with the errorContainer role.
- CircularProgressIndicator: Publishing, retry wait and card restore.

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Restoring | The app was killed and the chosen card is being asked for again (SL7). | Loading text: "Loading card…", in the chosen card's place. The form stays usable and Publish is disabled. | CircularProgressIndicator | The answer shows Card chosen or Not restored; a card the source no longer has leaves no card chosen. |
| Not restored | The chosen card could not be loaded again. | Message: "Could not load your chosen card."<br>Button: "Retry"<br>Button: "Choose card"<br>The form stays usable. | Card (errorContainer), OutlinedButton | Retry loads the card again; Choose card goes to SCR6. |
| Content | The form is empty, no card chosen. | Button: "Choose card"<br>Button: "Add photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Publish" | OutlinedButton, ExposedDropdownMenuBox, OutlinedTextField, Switch, Button | Choose card goes to SCR6. |
| Card chosen | A card and a version were chosen on SCR6 (M2.1, M3). | Chosen card: "Charizard · Base Set · Holo"<br>Button: "Change card"<br>Button: "Add photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Publish" | Button, OutlinedTextField | Publish creates the listing and opens SCR7. |
| Publishing | After tapping Publish (T4.1). | Loading text: "Publishing…" | CircularProgressIndicator | Success goes to SCR7 Published; failure goes to an error state. |
| Empty | Cannot occur | cannot occur: a form is not a list | cannot occur | none |
| Missing field | A field is empty (M4.3). | Message: "Some fields are empty. Fill in every field to publish."<br>Chosen card: "Charizard · Base Set · Holo"<br>Button: "Change card"<br>Button: "Add photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Publish" | Card (errorContainer), form | The user fills the field; the input stays. |
| No card or version | No card or no version is chosen (M3.2). | Message: "Choose a card and a version to publish."<br>Button: "Choose card"<br>Button: "Add photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Publish" | Card (errorContainer), OutlinedButton | Choose card goes to SCR6. |
| Invalid price | The price is not above zero (M4.4). | Message: "Enter a price above zero."<br>Chosen card: "Charizard · Base Set · Holo"<br>Button: "Change card"<br>Button: "Add photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Publish" | Card (errorContainer), OutlinedTextField | The user corrects the price. |
| Offline | No network when publishing (M4.5). | Message: "No network. Nothing was published. Your input is kept."<br>Chosen card: "Charizard · Base Set · Holo"<br>Button: "Change card"<br>Button: "Add photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Publish" | Card (errorContainer), form | The user connects and taps Publish. |
| Card source unreachable | The card source is down when publishing (M5.1). | Message: "The card source is not reachable. Publishing is blocked until you retry."<br>Button: "Retry"<br>Chosen card: "Charizard · Base Set · Holo"<br>Button: "Change card"<br>Button: "Add photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Publish" | Card (errorContainer), OutlinedButton | Retry publishes without retyping (M5.2). |
| Permission denied | Cannot occur | cannot occur: the photo is chosen with the system photo picker, which needs no permission | cannot occur | none |

Message position
- Each message sits directly above what is wrong: a missing field or a bad price above that field, "Choose a card and a version to publish." above the card, offline and unreachable above Publish.
- With the keyboard open in portrait, the message and its field are both in view. In landscape, when both cannot fit, the field wins and the message is one scroll above it.

Not built yet: "Add photo" is hidden until the photo stages, and a missing photo does not block Publish.

Accessibility notes
- Choosing a photo uses the system photo picker, so no permission is requested (L3).
- Every field keeps its label visible; the first field with an error receives focus and the message is announced.
- The Open to trade switch is one 48dp target with its label.

### SCR6. Pick card and version
Serves: M2, M3, C9, T4.1
Use cases: UC2
Purpose: Find an English card in the card source and choose one of the versions it lists.

Components
- Scaffold: Screen frame.
- TopAppBar: Title Choose card with a back arrow.
- OutlinedTextField: Search English card name; there is no way to type a card that is not found.
- Card: One search result with image, name and set.
- RadioButton: One per version the source lists.
- Button: Use this card, enabled once a version is chosen.
- ModalBottomSheet: The version choice, over the results. It opens fully, and Back, a swipe down, a tap outside or a tap on its handle closes it.
- CircularProgressIndicator: Search wait and load more.

Version choice, Loading versions, Versions unreachable and Versions offline show in the sheet, over the results they were opened from. Closing the sheet returns to the same results at the same place and forgets the chosen version.

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Content (results) | The search returned cards (M2.1). | Search field hint: "Search English card name"<br>Typed text: "Pika"<br>Sample result: "Charizard" / "Base Set"<br>Sample result: "Pikachu" / "Base Set" | OutlinedTextField, Card | Tap a result to choose its version. |
| Loading more | The user scrolled near the end of the results and the card source has more (C9.1). At the end of the results there is no text. | Search field hint: "Search English card name"<br>Typed text: "Pika"<br>Sample result: "Charizard" / "Base Set"<br>Sample result: "Pikachu" / "Base Set"<br>Loading text: "Loading more…" | OutlinedTextField, Card, CircularProgressIndicator | More results are added (Content) or loading fails. |
| Load more failed | Loading the next results failed, with no network or an unreachable card source; the shown results stay (C9.2). | Search field hint: "Search English card name"<br>Typed text: "Pika"<br>Sample result: "Charizard" / "Base Set"<br>Sample result: "Pikachu" / "Base Set"<br>Message: "Could not load more cards."<br>Button: "Retry" | OutlinedTextField, Card, Card (errorContainer), Button | Retry loads the next results. |
| Version choice | A card was tapped; the versions the source lists are offered (M3.1: no Holo for a card listed without it). | Card: "Pikachu"<br>Version heading: "Version"<br>Version options: "Normal", "Reverse"<br>Button: "Use this card" | ModalBottomSheet, RadioButton, Button | Use this card returns to SCR5 Card chosen; closing the sheet returns to the results. |
| Loading versions | A card was tapped and its versions are being loaded (C9.1). | Card: "Pikachu"<br>Version heading: "Version"<br>Loading text: "Loading versions…" | ModalBottomSheet, CircularProgressIndicator | The versions arrive (Version choice) or loading fails; closing the sheet returns to the results. |
| Versions unreachable | The card source cannot be reached while loading the versions (C9.2). | Card: "Pikachu"<br>Version heading: "Version"<br>Message: "Could not reach the card source."<br>Button: "Retry" | ModalBottomSheet, Card (errorContainer), Button | Retry loads the versions again; closing the sheet returns to the results. |
| Versions offline | No network while loading the versions. | Card: "Pikachu"<br>Version heading: "Version"<br>Message: "No network. Connect to search for cards." | ModalBottomSheet, Card (errorContainer) | Closing the sheet returns to the results; the user connects and taps the card again. |
| Searching | The search is running (C9.1). | Search field hint: "Search English card name"<br>Typed text: "Pika"<br>Loading text: "Searching cards…" | CircularProgressIndicator | Results arrive or the search fails. |
| Empty | Nothing searched yet. | Search field hint: "Search English card name"<br>Text: "Type a card name to search." | OutlinedTextField | The user types a name. |
| No match | No card matches the search (M2.2). | Search field hint: "Search English card name"<br>Typed text: "Zzz"<br>Text: "No card matches your search. You can only pick a card from the card source." | OutlinedTextField | The user changes the search. |
| Card source unreachable | The card source cannot be reached (C9.2, M5). | Message: "Could not reach the card source."<br>Button: "Retry" | Card (errorContainer), Button | Retry searches again. |
| Offline | No network. | Message: "No network. Connect to search for cards." | Card (errorContainer) | The user connects and searches again. |
| Permission denied | Cannot occur | cannot occur: this screen asks for no permission | cannot occur | none |

Accessibility notes
- Each result image has the card name as content description.
- Radio buttons are grouped with the heading Version, so a screen reader announces the group.

### SCR7. My listings
Serves: C5, C7, S1, C9, C11, T4.1, T5.2, T5.3
Use cases: UC2, UC4, UC6
Purpose: Show only the user's own listings and let them edit, mark as sold or delete.

Components
- Scaffold: Screen frame.
- TopAppBar: Title My listings.
- NavigationBar: Listings, My listings, Profile.
- Card: One own listing with the official card image and its status.
- Surface (non-clickable tag): Active or Sold status. A status is information, not an action.
- OutlinedButton / TextButton: Edit, Mark as sold, Delete; a sold listing offers Delete only (user decision).
- AlertDialog: Confirm delete and confirm mark as sold.
- Snackbar: Published, delete failed, mark as sold failed.
- CircularProgressIndicator: First load.

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Content | The user has listings (C5.1). | Sample row (active): "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Active"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Sample row (sold): "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>Tag: "Sold"<br>Button: "Delete" | Card, Surface (non-clickable tag), OutlinedButton, TextButton | Tap a title to open SCR4; Edit opens SCR8; the other buttons open dialogs. |
| Loading | First load (C9.1). | Loading text: "Loading your listings…" | CircularProgressIndicator | Listings arrive or loading fails. |
| Empty | The user posted nothing (C5.2). | Title: "You have not posted any listings"<br>Text: "Listings you post show here."<br>Button: "Create a listing" | Text in a Card, Button | Create a listing opens SCR5. |
| Load error | Loading failed (C9.2). | Message: "Could not load your listings."<br>Button: "Retry" | Card (errorContainer), Button | Retry loads again. |
| Offline with saved listings | No network and listings were loaded before (C11.1). | Message: "You are offline. Showing saved listings."<br>Sample row (active): "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Active"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Sample row (sold): "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>Tag: "Sold"<br>Button: "Delete" | Card (errorContainer), Card | Edit, Mark as sold and Delete are refused with a message until the network returns. |
| Offline with nothing saved | No network and nothing was loaded before (C11.2). | Title: "No network"<br>Text: "No saved listings yet. Connect to the network to load your listings." | Text in a Card | The network returns. |
| Published | The user just published (M4.1). | Sample row (active): "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Active"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Sample row (sold): "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>Tag: "Sold"<br>Button: "Delete"<br>Snackbar: "Listing published." | Snackbar, Card | The snackbar disappears. |
| Confirm delete | The user tapped Delete (C7.1). | Sample row (active): "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Active"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Sample row (sold): "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>Tag: "Sold"<br>Button: "Delete"<br>Dialog title: "Delete this listing?"<br>Dialog text: "It disappears for everyone. This cannot be undone."<br>Dialog buttons: "Delete", "Cancel" | AlertDialog | Delete or Cancel returns to Content. |
| Confirm mark as sold | The user tapped Mark as sold (S1.1). | Sample row (active): "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Active"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Sample row (sold): "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>Tag: "Sold"<br>Button: "Delete"<br>Dialog title: "Mark as sold?"<br>Dialog text: "It disappears from other users' listings. This cannot be undone."<br>Dialog buttons: "Mark as sold", "Cancel" | AlertDialog | Mark as sold or Cancel returns to Content. |
| Delete failed | Offline or refused (C7.2). | Sample row (active): "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Active"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Sample row (sold): "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>Tag: "Sold"<br>Button: "Delete"<br>Snackbar: "No network. The listing was not deleted." | Snackbar | The listing stays. |
| Mark as sold failed | Offline or refused (S1.3). | Sample row (active): "Charizard" / "Base Set · Holo" / "Near Mint · $120.00"<br>Tag: "Active"<br>Button: "Edit"<br>Button: "Mark as sold"<br>Button: "Delete"<br>Sample row (sold): "Pikachu" / "Base Set · Normal" / "Lightly Played · $4.50"<br>Tag: "Sold"<br>Button: "Delete"<br>Snackbar: "No network. The listing was not marked as sold." | Snackbar | The listing stays unsold. |
| Permission denied | Cannot occur | cannot occur: this screen asks for no permission | cannot occur | none |

Accessibility notes
- Each thumbnail has the card name as content description.
- Each action button names its listing in its content description, for example "Delete Charizard".
- Status is shown as text, never by colour alone. Sold uses surfaceContainerHighest with onSurfaceVariant; Active and Open to trade use tertiaryContainer.

### SCR8. Edit listing
Serves: C6, S2, C9
Use cases: UC4
Purpose: Change the photo, text, price, condition and open-to-trade mark of one's own listing.

Components
- Scaffold: Screen frame with a scrolling form.
- TopAppBar: Title Edit listing with a close arrow.
- OutlinedButton: Change photo.
- ExposedDropdownMenuBox: Condition.
- OutlinedTextField: Price, description, contact details.
- Switch: Open to trade.
- Button: Save.
- Card: Inline messages with the errorContainer role.
- CircularProgressIndicator: Listing load and save wait.

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Content | The form is filled with the current listing. | Fixed card: "Charizard · Base Set · Holo"<br>Fixed card note: "The card and version cannot be changed."<br>Button: "Change photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Save" | OutlinedTextField, Switch, Button | Save returns to the screen that opened SCR8 (SCR4 or SCR7). |
| Saving | After tapping Save. | Loading text: "Saving…" | CircularProgressIndicator | Success goes to the screen that opened SCR8; failure goes to an error state. |
| Loading | The listing is being loaded: the screen gets only its id (C9.1). | Loading text: "Loading listing…" | CircularProgressIndicator | The listing arrives (Content) or loading fails (Load error). |
| Load error | Loading the listing failed (C9.2). | Message: "Could not load this listing."<br>Button: "Retry" | Card (errorContainer), Button | Retry loads again. |
| Empty | Cannot occur | cannot occur: a form is not a list | cannot occur | none |
| Incomplete | A field is empty (C6.3). | Message: "Some fields are empty. Fill in every field to save. The old listing stays."<br>Fixed card: "Charizard · Base Set · Holo"<br>Fixed card note: "The card and version cannot be changed."<br>Button: "Change photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Save" | Card (errorContainer), form | The user fills the field. |
| Invalid price | The price is not above zero. | Message: "Enter a price above zero. The old listing stays."<br>Fixed card: "Charizard · Base Set · Holo"<br>Fixed card note: "The card and version cannot be changed."<br>Button: "Change photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Save" | Card (errorContainer), OutlinedTextField | The user corrects the price. |
| Offline | No network when saving (C6.2, S2.3). | Message: "No network. Nothing was saved. Buyers still see the old listing."<br>Fixed card: "Charizard · Base Set · Holo"<br>Fixed card note: "The card and version cannot be changed."<br>Button: "Change photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Save" | Card (errorContainer), form | The user connects and taps Save. |
| Save failed | The server refused the save (C6.3). | Message: "Could not save. The old listing stays."<br>Fixed card: "Charizard · Base Set · Holo"<br>Fixed card note: "The card and version cannot be changed."<br>Button: "Change photo"<br>Condition field label: "Condition"<br>Price field label: "Price (USD)"<br>Description field label: "Description"<br>Contact field label: "Contact details"<br>Switch: "Open to trade"<br>Button: "Save" | Card (errorContainer), form | The user taps Save again. |
| Sold meanwhile | The listing was marked as sold on another device. | Title: "This listing is sold"<br>Text: "A sold listing cannot be edited."<br>Button: "Back to my listings" | Text in a Card, Button | Back to my listings goes to SCR7. |
| Deleted meanwhile | The listing was deleted on another device. | Title: "This listing is no longer available"<br>Button: "Back to my listings" | Text in a Card, Button | Back to my listings goes to SCR7. |
| Permission denied | Cannot occur | cannot occur: the photo is chosen with the system photo picker, which needs no permission | cannot occur | none |

Accessibility notes
- Changing the photo uses the system photo picker, so no permission is requested (L3).
- The read-only card line is plain text, not a disabled field, so it stays readable at 4.5:1.
- The close arrow has the content description "Close".

### SCR9. Profile
Serves: C8, C4, C9, T4.1
Use cases: UC1
Purpose: Change the profile picture and name, and log out.

Components
- Scaffold: Screen frame.
- TopAppBar: Title Profile.
- NavigationBar: Listings, My listings, Profile.
- OutlinedButton: Change picture.
- OutlinedTextField: Name.
- Button: Save.
- TextButton: Log out.
- Card: Inline messages with the errorContainer role.
- CircularProgressIndicator: Load and save wait.

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Content | The profile is loaded (C8.1). | Content description: "Your profile picture"<br>Button: "Change picture"<br>Name field label: "Name"<br>Typed text: "Alex Rivera"<br>Button: "Save"<br>Button: "Log out" | OutlinedTextField, OutlinedButton, Button, TextButton | Save stays here; Log out goes to SCR1. |
| Loading | The profile is loading (C9.1). | Loading text: "Loading profile…" | CircularProgressIndicator | The profile arrives or loading fails. |
| Empty | Cannot occur | cannot occur: a profile always exists after sign-up | cannot occur | none |
| Load error | Loading failed (C9.2). | Message: "Could not load your profile."<br>Button: "Retry" | Card (errorContainer), Button | Retry loads again. |
| Saving | After tapping Save. | Loading text: "Saving…" | CircularProgressIndicator | Success returns to Content; failure goes to Save failed. |
| Empty name | The name field is empty (C8.2). | Message: "The name cannot be empty. Your old name is kept."<br>Content description: "Your profile picture"<br>Button: "Change picture"<br>Name field label: "Name"<br>Typed text: "Alex Rivera"<br>Button: "Save"<br>Button: "Log out" | Card (errorContainer), OutlinedTextField | The user types a name. |
| Save failed | The save failed (C8.3). | Message: "Could not save. Your old picture and name are kept."<br>Content description: "Your profile picture"<br>Button: "Change picture"<br>Name field label: "Name"<br>Typed text: "Alex Rivera"<br>Button: "Save"<br>Button: "Log out" | Card (errorContainer) | The user taps Save again. |
| Offline | No network. | Message: "No network. Changes cannot be saved. You can still log out."<br>Content description: "Your profile picture"<br>Button: "Change picture"<br>Name field label: "Name"<br>Typed text: "Alex Rivera"<br>Button: "Save"<br>Button: "Log out" | Card (errorContainer) | Log out still works (C4.3). |
| Permission denied | Cannot occur | cannot occur: the picture is chosen with the system photo picker, which needs no permission | cannot occur | none |

Accessibility notes
- Changing the picture uses the system photo picker, so no permission is requested (L3).
- Log out clears the back stack, so back from SCR1 shows no listing (C4.2) and works with no network (C4.3).

## Traceability

| Requirement | Priority | Screens | Use cases |
|---|---|---|---|
| C1 | Must | SCR2 | UC1 |
| C2 | Must | SCR1 | UC1 |
| C3 | Must | SCR1 | UC1 |
| C4 | Must | SCR9 | UC1 |
| C5 | Must | SCR7 | UC4 |
| C6 | Must | SCR8 | UC4 |
| C7 | Must | SCR4, SCR7 | UC4 |
| C8 | Must | SCR4, SCR9 | UC1, UC3 |
| C9 | Must | SCR3, SCR4, SCR6, SCR7, SCR8, SCR9 | UC1, UC2, UC3, UC4 |
| C10 | Must | SCR3 | UC3 |
| C11 | Must | SCR3, SCR7 | UC3, UC4 |
| M1 | Must | SCR1 | UC1 |
| M2 | Must | SCR6 | UC2 |
| M3 | Must | SCR5, SCR6 | UC2 |
| M4 | Must | SCR5 | UC2 |
| M5 | Must | SCR5 | UC2 |
| M6 | Must | SCR3 | UC2, UC3 |
| M7 | Must | SCR4 | UC3 |
| M8 | Must | SCR4 | UC3 |
| S1 | Should | SCR4, SCR7 | UC6 |
| S2 | Should | SCR3, SCR4, SCR5, SCR8 | UC2, UC4 |
| S3 | Should | SCR3 | UC5 |
| S4 | Should | SCR3 | UC5 |
| T2.1 | Must | no screen: checked by code review | none |
| T3.1 | Must | SCR3, SCR4 | UC3 |
| T4.1 | Must | SCR3, SCR4, SCR6, SCR7, SCR9 | UC1, UC3, UC4 |
| T5.1 | Must | SCR3, SCR5 | UC2 |
| T5.2 | Must | SCR3, SCR7 | UC3, UC4 |
| T5.3 | Must | SCR3, SCR7 | UC3, UC4 |
| T5.4 | Must | SCR3 | UC3 |
| T5.5 | Must | no screen: checked by code review | none |
| T8.1 | Must | all screens: DESIGN.md seed and colour roles | none |
| T8.2 | Must | all screens: DESIGN.md light and dark schemes, and the wireframes theme toggle | none |
| T8.3 | Must | all screens: DESIGN.md dynamic colour paragraph | none |
| T8.4 | Must | all screens: DESIGN.md type roles | none |
| T8.5 | Must | all screens: EXPERIENCE.md components of each screen | none |
| T8.6 | Must | no screen: checked by dependency review | none |
| T8.7 | Must | no screen: checked by previews and the files in docs/screenshots | none |

| Screen | Requirements it serves |
|---|---|
| SCR1 | C2, C3, M1 |
| SCR2 | C1 |
| SCR3 | M6, C9, C10, C11, S3, S4, S2, T3.1, T4.1, T5.1, T5.2, T5.3, T5.4 |
| SCR4 | M7, M8, C9, C8, S2, S1, C7, T3.1, T4.1 |
| SCR5 | M4, M5, M3, S2, T5.1 |
| SCR6 | M2, M3, C9, T4.1 |
| SCR7 | C5, C7, S1, C9, C11, T4.1, T5.2, T5.3 |
| SCR8 | C6, S2, C9 |
| SCR9 | C8, C4, C9, T4.1 |

Must requirements with a UI and no screen: none.
Must requirements with a UI and no use case: none.
Screens with no requirement: none.
The borderline placements are T3.1 and T4.1: both are checked by something visible on the phone (a tap that opens details, loading indicators), so they sit on screens. C8 on SCR4 and UC3 is also borderline: it is shown there because of the user's decision 2.

## Reported, not added

- Splash or session-check screen: came up for C3. C3 is covered by the Checking session state on SCR1, so no screen was added.
- Settings screen: came up for the theme. The theme follows the system (T8.2), so no requirement asks for a screen.
- Seller profile screen: came up for the seller's name and picture. The user decided they show on SCR4 only (C8), so no screen was added.
- Search and filter with no network (S3, S4): no requirement says what happens. SCR3 has no state for it. The PRD should say whether they run on saved listings.
- SPEC.md open question 3 still lists the four gaps the user answered above. SPEC.md was not edited.
- SPEC.md open question 1 (Navigation Compose or Navigation 3) does not change any screen here.
- SPEC.md open question 2 (how to trigger C3.2 and M5 for a check) is not a UX choice; the states Session ended and Card source unreachable exist.

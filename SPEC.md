# SwapCard spec

**Goal:** give Pokemon card trading a dedicated place, where a seller posts a card on one phone and a buyer on another sees the exact card and version, both prices and how to reach the seller.

Part 1 is [docs/PRD.md](docs/PRD.md). If this file and the PRD disagree, the PRD wins. Read this file before building any feature.

"On the phone" means the app running on the emulator. Checks that need two users use two emulators, or an emulator and a phone.

## Features

### Account (Must, in progress)
Covers C1, C2, C3, C4, M1. Sign up and log in use Firebase Authentication (llms.txt point 6).

**C1. Sign up**
- C1.1 I sign up with valid details and I am signed in.
- C1.2 I sign up with invalid details and see a message.
- C1.3 I sign up with details that are already used and see a message.

**C2. Log in**
- C2.1 I log in with correct details and see the listings.
- C2.2 I log in with wrong details and see a message.
- C2.3 I log in with no network and see a message.

**C3. Stay logged in**
- C3.1 I reopen the app and I am not asked to log in.
- C3.2 I reopen the app with a saved session that is no longer valid and I am asked to log in again.

**C4. Log out**
- C4.1 I log out and I am asked to log in.
- C4.2 I log out, press back and see no listing.
- C4.3 I log out with no network and I am still logged out.

**M1. No listings without login**
- M1.1 I open the app while logged out and it asks me to log in or sign up.
- M1.2 I open the app logged out with no network and see no listing, not even one loaded earlier.

### Profile (Must, in progress)
Covers C8.

**C8. Edit picture and name**
- C8.1 I change my picture and name, reopen the app and see the new values.
- C8.2 I save an empty name and the old values stay.
- C8.3 A save fails and the old values stay.

### Create listing (Must, in progress)
Covers M2, M3, M4, M5.

**M2. Pick an official card**
- M2.1 I pick an English card, publish, and my listing has its official name, set and image (the image if the card source has one).
- M2.2 I search for a card with no match and I am told so.
- M2.3 I look for a way to type in my own card and there is none.
- M2.4 I search Pikachu, scroll to the end, and see no card from a Pokemon TCG Pocket set (for example Genetic Apex).

**M3. Pick a version**
- M3.1 I pick a card listed without holo and holo is not offered.
- M3.2 I publish with no version chosen and the app asks for one.

**M4. Publish**
- M4.1 I publish with photo, condition, price in USD, description and contact details filled, and it appears in my listings.
- M4.2 I open the condition choices and see Near Mint, Lightly Played, Moderately Played, Heavily Played and Damaged.
- M4.3 I publish with a field missing: nothing is published, I am told why and my input stays.
- M4.4 I publish with a price that is not above zero: nothing is published, I am told why and my input stays.
- M4.5 I publish with no network: nothing is published, I am told why and my input stays.

**M5. Card source unreachable**
- M5.1 I try to publish while the card source is unreachable: publishing is blocked and my input stays.
- M5.2 The card source is back, I retry, and it publishes without retyping.

### Feed (Must, in progress)
Covers M6, C9, C10. C9 applies to every screen that loads content.

**M6. See other users' listings**
- M6.1 User A publishes and user B sees A's photo and text.
- M6.2 User A publishes twice and user B sees the newer listing first.
- M6.3 User B refreshes with no network: earlier listings stay and the app says so.

**C9. Loading indication**
- C9.1 I load content on a slow network and see a loading indication.
- C9.2 Loading fails and I see a message and a retry.

**C10. Load more**
- C10.1 I scroll near the end of the listings and older ones appear.
- C10.2 Loading more fails: the shown listings stay and I can retry.

### Listing details (Must, in progress)
Covers M7, M8.

**M7. All details**
- M7.1 I open a listing and see card, version, the seller's photo, the official image if the card source has one, condition, price, description and contact details.
- M7.2 I open a listing that was deleted meanwhile and I am told it is unavailable.
- M7.3 I open another user's listing and see no password or login email.

**M8. Market price**
- M8.1 I open a listing and see the asking price and the TCGplayer market price in USD for that version.
- M8.2 I open a listing whose version has no TCGplayer price and see "no market price".
- M8.3 I open a listing while the card source is unreachable and see "market price unavailable".

### My listings (Must, in progress)
Covers C5, C6, C7.

**C5. My own listings**
- C5.1 I open my listings and see only mine.
- C5.2 I open my listings with none posted and I am told so.

**C6. Edit**
- C6.1 I edit the text and photo of my listing and another phone shows the changes.
- C6.2 I save an edit while offline: the old listing stays and I see a message.
- C6.3 I save an incomplete edit: the old listing stays and I see a message.
- C6.4 I open another user's listing and cannot edit it.

**C7. Delete**
- C7.1 I delete my listing, confirm, and it disappears on both phones.
- C7.2 I delete while offline: the listing stays and I see a message.
- C7.3 I open another user's listing and cannot delete it.

### Offline (Must, not started)
Covers C11.

**C11. Previously loaded listings**
- C11.1 I turn on airplane mode and previously loaded listings are still shown with their images.
- C11.2 I open the app with no network and nothing loaded before, and I am told so.

### Sold and trade (Should, in progress)
Covers S1, S2.

**S1. Mark as sold**
- S1.1 I mark my listing as sold and my listings show it as sold.
- S1.2 I mark my listing as sold and it disappears from another user's listings.
- S1.3 I mark as sold with no network: it stays unsold and I see a message.
- S1.4 I open another user's listing and cannot mark it as sold.

**S2. Open to trade**
- S2.1 I set "open to trade" while posting and another phone shows "open to trade".
- S2.2 I clear it by editing and the mark disappears on the other phone.
- S2.3 I change it with no network: I am told it was not saved and buyers still see the old value.

### Search and filter (Should, not started)
Covers S3, S4.

**S3. Search by card name**
- S3.1 I search a card name and see only that card's listings.
- S3.2 I search with no match and I am told there are no results.

**S4. Filter by condition**
- S4.1 I choose Near Mint and see only Near Mint listings.
- S4.2 I choose a condition with no listings, I am told so and I can clear the filter.

## Course technical requirements (Must)

Quoted from [llms.txt](llms.txt). Point 6 (users) is covered by C1 to C8.

### Point 2: code organization
> **Code organization:** modular MVVM code, no duplicated code, clean and tidy, short functions. Use what was taught: `ViewModel`, `StateFlow`, Room, Ktor, Metro for DI.

- T2.1 Review of the code finds MVVM with `ViewModel`, `StateFlow`, Room, Ktor and Metro, short functions and no duplicates.

### Point 3: navigation
> **Navigation** with Navigation Compose, as taught: type-safe routes, passing ids between screens.

Answered (open question 1): Navigation 3, as taught in lecture 6. A "route" here is a type-safe NavKey.

- T3.1 I tap a listing and its own details open, through a type-safe route that passes its id.

### Point 4: no blocking work on the main thread
> **No blocking work on the main thread:** network and database work is asynchronous, with loading indicators in the right places.

- T4.1 I use the app on a slow network: it keeps responding and shows loading indicators.

### Point 5: data
> **Data:** local and remote storage, incremental loading, and a cache of both objects and images in a local Room database. Firebase's own offline features are not your local store. Coil (or similar) is allowed for images only.

- T5.1 Remote storage: a listing published on one device appears on a second device.
- T5.2 Listings cached in Room: after a restart in airplane mode, loaded listings are still shown.
- T5.3 Images cached: after a restart in airplane mode, their images are still shown, and Coil is used for images only.
- T5.4 Incremental loading: I scroll to the end and the next batch of listings loads.
- T5.5 Local store: review of the code finds that Room, not Firebase's offline features, is the local store.

### Point 8: Material Design 3
> **Material Design 3:** the whole UI is built with Compose Material 3 (`androidx.compose.material3`) and follows the M3 guidelines:
> - One app theme (`MaterialTheme`) with your own light and dark color schemes, generated from a seed color (for example with Material Theme Builder). The app follows the system light or dark setting.
> - Dynamic color: on Android 12 and later the app uses the wallpaper colors (`dynamicLightColorScheme`, `dynamicDarkColorScheme`), and falls back to your own schemes on older devices.
> - Typography: a `Typography` in the theme, and all text uses its roles (`titleLarge`, `bodyMedium` ...). No hard-coded colors or font sizes in screens.
> - M3 components used as the guidelines intend: `Scaffold`, top app bar, navigation bar, cards, FAB, dialogs or bottom sheets, snackbars. No Material 2 (`androidx.compose.material`) dependency.
> - Evidence: previews of every screen in light and dark, and screenshots of the main screens in light, dark and dynamic color in `docs/screenshots/`.

- T8.1 Seed theme: one `MaterialTheme` holds light and dark schemes generated from a seed color.
- T8.2 Light and dark: I switch the system setting and the app follows.
- T8.3 Dynamic color: on Android 12+ the app takes the wallpaper colors, and on an older device it shows its own schemes.
- T8.4 Typography: all text uses theme roles, and screens have no hard-coded colors or font sizes.
- T8.5 M3 components: screens use the listed components as the guidelines intend.
- T8.6 No Material 2: the dependencies contain no `androidx.compose.material`.
- T8.7 Evidence: every screen has light and dark previews, and `docs/screenshots/` shows light, dark and dynamic color.

## Data model

Room is the local store (T5.5). It is a copy of what this phone fetched, and the server holds the truth. Enums are stored as TEXT, and points in time as INTEGER (milliseconds since 1970, UTC). The reasons are in decisions [0009](docs/decisions/0009-picture-addresses-in-room.md), [0010](docs/decisions/0010-refresh-from-a-bookmark.md) and [0011](docs/decisions/0011-log-out-empties-the-phone.md).

### Room table `listings`
Primary key: `id`. No index: no query is slow (lecture 8, slide 14). `sellerId` holds a `profiles.id`, with no declared foreign key.

| Column | Type | Null? | Read by |
|---|---|---|---|
| `id` | TEXT | no | T3.1, M7.1: opens one listing |
| `sellerId` | TEXT | no | C5.1, M6.1, C6.4, C7.3, S1.4; finds the seller for SCR4 |
| `cardId` | TEXT | no | M8.1: asks TCGdex for the market price |
| `cardName` | TEXT | no | M2.1, M7.1, S3.1; SCR3, SCR4, SCR7, SCR8 |
| `setName` | TEXT | no | M2.1; SCR3, SCR4, SCR7, SCR8 |
| `cardImageUrl` | TEXT | yes: the card source has no image for some cards | M2.1, M7.1, T5.3, C11.1; SCR3, SCR4, SCR7. The address as TCGdex sends it, without size or ending; the screen adds them |
| `version` | TEXT | no | M7.1, M8.1; SCR3, SCR4, SCR7, SCR8 |
| `photoUrl` | TEXT | yes, only until the photo stages (5.3 and 5.6); then no (M4.3) | M6.1, M7.1, C6.1, C11.1; SCR3, SCR4 |
| `condition` | TEXT | no | M7.1, S4.1; SCR3, SCR4, SCR7, SCR8 |
| `priceCents` | INTEGER | no | M7.1, M8.1; SCR3, SCR4, SCR7, SCR8 |
| `description` | TEXT | no | M7.1, C6.1; SCR4, SCR8 |
| `contactDetails` | TEXT | no | M7.1; SCR4, SCR8 |
| `openToTrade` | INTEGER (0 or 1) | no | S2.1, S2.2; SCR3, SCR4, SCR8 |
| `sold` | INTEGER (0 or 1) | no | S1.1, S1.2; SCR3 leaves sold rows out, SCR4 and SCR7 show the tag |
| `createdAt` | INTEGER | no | M6.2 (newest first), C10.1 |

Create listing has no photo before the photo stages, so `photoUrl` may be null until then. Making it required later needs a Room migration.

### Room table `profiles`
Primary key: `id`. One row for the signed-in user and one for each seller of a saved listing.

| Column | Type | Null? | Read by |
|---|---|---|---|
| `id` | TEXT | no | finds the seller for SCR4 and the signed-in user for SCR9 |
| `name` | TEXT | no | C8.1; SCR4, SCR9 |
| `pictureUrl` | TEXT | yes: sign-up asks for no picture | C8.1; SCR4, SCR9 |

### Preferences DataStore values
How far each list was loaded (lecture 8, slides 43 and 46). A missing bookmark means that list was never loaded, which is not the same as an empty list (C11.2, C5.2).

| Value | Type | Missing when | Read by |
|---|---|---|---|
| `feedBookmark` | Long | the Feed was never loaded | C6.1, C7.1, S1.2, C11.2: the server time of the newest change received |
| `myListingsBookmark` | Long | My listings was never loaded | C6.1, C7.1, C11.2: the same, for My listings |
| `feedOldestLoaded` | Long | no Feed listing was loaded yet | C10.1, T5.4: the `createdAt` of the oldest Feed listing loaded by scrolling |

A first load that finds no listing saves the bookmark as 0. The list then counts as loaded and empty, and the next opening does a first load again.

### What is cached
| What | Where | Until |
|---|---|---|
| Listings and profiles | Room | log out or session ended |
| Bookmarks and `feedOldestLoaded` | Preferences DataStore | log out or session ended |
| Pictures | Coil's disk cache; Room keeps only the address | Coil drops the least recently used when full |
| List of card sets, for the set names in card search, and which of them are Pokemon TCG Pocket sets (M2.4) | memory, loaded when Pick card opens | the app process ends |
| Card search results, versions, market price | not cached | |

Loaded listings are never cleaned up before log out. Android backup is off, and all app data is left out of a transfer to another phone, so this data is not copied off the phone.

### When it refreshes
| When | What is asked |
|---|---|
| The Feed opens for the first time | The newest 20 listings |
| My listings opens for the first time | All of the user's own listings |
| Either one opens again, Retry, or a pull on the Feed | Every change since that list's bookmark |
| The user scrolls near the end of the Feed | The next 20 listings older than `feedOldestLoaded` |
| Listing details or Edit listing opens | That listing and its seller's profile (M7.2) |
| Profile opens | The user's own profile |
| The user's own change succeeded on the server | Nothing: the change is saved in Room |
| Card search | 20 results at a time, never saved |

- Saved rows show while a refresh runs. If it fails, they stay (M6.3).
- Order of saving: first the rows, in one Room transaction, then the bookmark or `feedOldestLoaded`. If the app dies in between, the same changes are asked for again and nothing is lost.
- A list with no bookmark shows no saved rows, and its first load replaces that list's rows: one Room transaction deletes them (Feed: listings of other users; My listings: the user's own) and saves the new ones. This covers a log out or a first load that stopped halfway.
- Listings are saved together with their sellers' profiles, so saved details always have a seller name.
- Only loading or refreshing a list moves its bookmark.
- The Feed shows only listings from `feedOldestLoaded` on. A refresh may bring an older one; it stays hidden until scrolling reaches it, so no gap shows.
- A listing the server marks as removed is deleted from Room. A listing sold by another user stays with `sold` set, and the Feed leaves it out.
- Log out and session ended (C3.2) clear the DataStore values first, then empty both Room tables. This works with no network (C4.3). A server answer that arrives afterwards is thrown away. This starts in stage 5: until there is a server to load from again, log out keeps the rows and the session hides them.

### Who wins on a conflict
- **Two phones change the same listing or profile:** the last change that reached the server wins.
- **Sold or deleted first:** a later edit is refused, because sold and deleted cannot be undone (SCR8: Sold meanwhile, Deleted meanwhile).
- **Room and the server differ:** the server wins. Room never holds an unsent change, because a change with no network is refused (M4.5, C6.2, C7.2, S1.3).

### Not decided yet: the Firestore half
To be filled in after lecture 9: the documents and their fields, how the "removed" mark is stored and how long it is kept, how Firestore sets the time of a change (the server sets it, D8), and the queries and indexes for "changed since" and "older than".

### Left out, because nothing reads it
| Left out | Why |
|---|---|
| Seller name and picture on a listing | They are in `profiles`, so a rename shows on old listings |
| Login email | Never shown (M7.3) |
| Time of the last change, per listing | No screen shows it; the bookmark is enough |
| A "removed" mark | The row is deleted |
| A "waiting to send" mark | There is no outbox (decision 0004) |
| A "saved at" time | Nothing expires |
| "End of list reached" | One extra request after a restart finds out |
| Market price and its currency | Not stored; offline shows "Market price unavailable" |
| Currency of the asking price | Always USD |
| Set id, card number, rarity, sold date | No screen shows them |
| Picture bytes | Coil's disk cache has them |

## Out of scope

Never:
- Likes, comments or followers.
- Listings without an official card.
- Payments or shipping in the app.

Future improvements, brought in only when every Must and Should works:
- F1. In-app chat.
- F2. Full trading with swap offers.
- F3. WhatsApp or call buttons.
- F4. Browsing without an account.
- F5. Cards in other languages.

## Done means (for a feature)

CI and pull requests are set up before the first feature.

- Its spec item and acceptance checks are in this file before any code is written.
- The agent's plan was reviewed, corrected and saved in `docs/plans/`.
- It was implemented on a feature branch.
- It builds, lint passes and tests pass.
- Every one of its checks passes on the phone.
- Its tests were checked to fail when the logic breaks.
- The review subagent checked the diff first, then a person reviewed it with the course review checklist, in a pull request.
- The pull request links the spec item and the plan.
- CI ran the tests on the pull request and was green before the merge to `main`.
- `docs/ai-log.md` has the main prompts and session links, and `REVIEW_LOG.md` has what the agent got wrong and how it was fixed.
- Every changed file is listed.

For the whole project: the submitted version is a tagged GitHub release with a release APK (llms.txt point 9, Release).

## Open questions

1. Navigation library, answered by Daniel on 17.12.2026 (step 2.5): Navigation 3, the library taught in lecture 6. Lecture 6 treats navigation-compose as a review finding.
2. How are C3.2 (session no longer valid) and M5 (card source unreachable while the phone is online) triggered for a check? Answer before Account and Create listing are built.
   - Open. Planned trigger for C3.2, to be verified in step 5.1: disable the user in the Firebase console, then reopen the app. Step 5.1 also checks that the app's reload on launch notices it.
   - Open for M5. Tried in step 4.1 (30.12.2026): `adb shell settings put global http_proxy 10.0.2.2:9` does not work, because Android connects directly when the proxy cannot be reached. `adb root`, which a firewall rule needs, is refused on a Play Store image. Decided by Daniel: no other emulator now, so M5.1 and M5.2 rest on unit tests and are not checked on the emulator.
3. PRD gaps, answered by Daniel on 17.12.2026 (step 2.3, recorded in docs/ux/EXPERIENCE.md):
   - Account: sign-up asks for name, email and password.
   - Profile: other users see the seller's name and picture on the listing details screen, above the contact details.
   - Sold and trade: a sold listing cannot be edited, but the owner can still delete it.
   - Search and filter: search matches the start of a card name, ignoring case.

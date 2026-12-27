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
- M2.1 I pick an English card, publish, and my listing has its official name, set and image.
- M2.2 I search for a card with no match and I am told so.
- M2.3 I look for a way to type in my own card and there is none.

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
- M7.1 I open a listing and see card, version, both images, condition, price, description and contact details.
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

## Open questions

1. Navigation library, answered by Daniel on 17.12.2026 (step 2.5): Navigation 3, the library taught in lecture 6. Lecture 6 treats navigation-compose as a review finding.
2. How are C3.2 (session no longer valid) and M5 (card source unreachable while the phone is online) triggered for a check? Answer before Account and Create listing are built.
   - Open. Planned trigger for C3.2, to be verified in step 5.1: disable the user in the Firebase console, then reopen the app. Step 5.1 also checks that the app's reload on launch notices it.
   - Open. Planned trigger for M5, to be verified in step 4.1: `adb shell settings put global http_proxy 10.0.2.2:9`, and `:0` to restore. A global proxy may also stop Firestore, so step 4.1 must check that only the card source fails.
3. PRD gaps, answered by Daniel on 17.12.2026 (step 2.3, recorded in docs/ux/EXPERIENCE.md):
   - Account: sign-up asks for name, email and password.
   - Profile: other users see the seller's name and picture on the listing details screen, above the contact details.
   - Sold and trade: a sold listing cannot be edited, but the owner can still delete it.
   - Search and filter: search matches the start of a card name, ignoring case.

# Back-button test

Run on the emulator after every change to navigation, and paste the result into the pull request (lecture 6). Each row comes from `docs/navigation.md`: the moves in section 3 and the Back rules in section 4.

Screen names come from `docs/navigation.md`. On the screen, Login shows the title "Log in to SwapCard", Feed shows "Listings", Listing details shows "Listing", Create listing shows "New listing" and Pick card shows "Choose card".

Accounts and listings are in memory until step 5.1. "Log in" means the sample account `alex@example.com` with any password; it owns Blastoise (active) and Snorlax (sold). The other listings, for example Pikachu, belong to other users. Rows are logged in with the sample account unless they say "Logged out". A row that starts on Listings may continue from the row before it, when that row ended on Listings. Only the logged-out rows and row 7 need a fresh launch: `am force-stop` (command below) and then the launcher. Row 15 leaves a new account signed in, so log out and log in with the sample account after it.

Result: ✓ as expected, ✗ with what happened instead, "to run" when the row changed and was not run since.

| # | Do | Expect | Source | Result |
|---|---|---|---|---|
| 1 | Fresh launch, logged out. Back. | Login, then the app closes. | SCR1 Back | ✓ |
| 2 | Logged out: Login, Create account. Back. Back. | Sign up, then Login, then the app closes. | move 1, SCR2 Back | ✓ |
| 3 | Logged out: Login, Create account, sign up with a name, a new email and a password of 6 characters. Back. | Listings with the bar, then the app closes. Back never shows Sign up or Login. | move 3, SCR3 Back | ✓ |
| 4 | Logged out: log in. Back. | Listings with the bar, then the app closes. Back never shows Login. | move 4, SCR3 Back | ✓ |
| 5 | Listings: tap Pikachu. Back. Tap Pikachu, then the top bar arrow. | Listing with no bar, then Listings, both times. | moves 11, 28, SCR4 Back | ✓ |
| 6 | Listings: tap Pikachu. Rotate. Back. | The same listing after the rotation, then Listings. | T3.1, SCR4 Back | ✓ |
| 7 | Listings: tap Pikachu. Home. Kill the process (command below). Open the app from the launcher. Back. | Login, because the session is lost with the process until step 5.1. Then the app closes and no listing shows. | process death | ✓ |
| 8 | Listings: double-tap Pikachu fast. Back. | One Listing, and one Back reaches Listings. | dropUnlessResumed | ✓ |
| 9 | Listings: New listing. Back. | New listing with no bar, then Listings. | move 12, SCR5 Back | ✓ |
| 10 | Listings: New listing, Choose card. Back. Back. | Choose card, then New listing, then Listings. | move 15, SCR6 and SCR5 Back | ✓ |
| 11 | New listing, Choose card, search "Pika", tap a result. Back. | The version sheet over the results, then the same results, still on Choose card. | move 16, SCR6 Back | ✓ |
| 12 | As row 11, but tap where the top bar arrow is, behind the sheet, instead of Back. Then the arrow again. | The sheet closes and the search results stay, then New listing. | move 33, SCR6 Back | ✓ |
| 13 | New listing, Choose card, search "Pika", tap a result, choose a version, Use this card. Back. | New listing with the card, then Listings. Back never returns to Choose card. | move 17, SCR5 Back | ✓ |
| 14 | From Listings: New listing, choose a card, fill every field, Publish. Back. | My listings with "Listing published.", then Listings. | move 19, SCR7 Back | ✓ |
| 15 | Logged out: sign up with a new email, open My listings (it is empty), Create a listing, Back. Create a listing again, publish. Back. | New listing, then My listings. After publishing, My listings, then Listings, never New listing. | moves 22, 19, SCR7 Back | ✓ |
| 16 | My listings. Back. | Listings. | SCR7 Back | ✓ |
| 17 | Profile. Back. | Listings. | SCR9 Back | ✓ |
| 18 | My listings, Edit on Blastoise. Back. | Edit listing with no bar, then My listings with the bar. | move 21, SCR8 Back | ✓ |
| 19 | My listings, tap Blastoise, Edit. Back. Back. | Edit listing, then Listing, then My listings. | moves 20, 30, SCR8 and SCR4 Back | ✓ |
| 20 | My listings, Edit on Blastoise, change the description, Save. Back. | My listings, then Listings. Back never returns to Edit listing. | move 25, SCR7 Back | ✓ |
| 21 | My listings, tap Blastoise, Edit, change the description, Save. Back. Back. | Listing with the new description, then My listings, then Listings. | move 25, SCR4 and SCR7 Back | ✓ |
| 22 | My listings, tap Blastoise, Delete. Back. | The dialog opens, then closes like Cancel, and Listing stays. | move 32, any dialog | ✓ |
| 23 | My listings, tap Blastoise, Delete, Delete in the dialog. Back. | My listings without Blastoise, then Listings. Back never returns to the deleted listing. | move 31, SCR7 Back | ✓ |
| 24 | Profile, Log out. Back. | Login, then the app closes. No listing shows. | move 10, C4.1, C4.2 | ✓ |
| 25 | Profile, Log out, log in again. Back. | Listings with the bar, then the app closes. | moves 10, 4 | ✓ |

Commands (PowerShell):

```
# Fresh launch: stop the app, then open it from the launcher.
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am force-stop com.danielfitoussi.swapcard

# Row 7 only, after Home: kill the process as the system would.
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am kill com.danielfitoussi.swapcard
```

Run by: Daniel.
- Rows 11 to 13: 30.12.2026. Commit: branch feat/version-sheet, on top of 2ce289f.
- All other rows: 27.12.2026. Commit: branch fix/stage-3-fixes, on top of 6dad9dd.

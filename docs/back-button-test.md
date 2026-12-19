# Back-button test

Run on the emulator after every change to navigation, and paste the result into the pull request (lecture 6). Each row comes from `docs/navigation.md`: the moves in section 3 and the Back rules in section 4. Until the real screens exist, the moves use the "Temporary:" buttons.

Screen names come from `docs/navigation.md`. On the screen, Login shows the title "Log in to SwapCard", Create listing shows "New listing" and Pick card shows "Choose card".

Result: ✓ as expected, ✗ with what happened instead.

| # | Do | Expect | Source | Result |
|---|---|---|---|---|
| 1 | Launch the app. Back. | Login, then the app closes. | SCR1 Back | ✓ |
| 2 | Login: Temporary: create account. Back. | Sign up, then Login. | move 1, SCR2 Back | ✓ |
| 3 | Sign up: Temporary: log in. Back. | Listings with the bar, then the app closes. | move 3, SCR3 Back | ✓ |
| 4 | Listings: Temporary: open listing. Back. | Listing with its id and no bar, then Listings. | move 11, move 28 | ✓ |
| 5 | Listings: open listing. Rotate. Back. | The same listing and id after the rotation, then Listings. | T3.1, SCR4 Back | ✓ |
| 6 | Listings: open listing. Home. Kill the process (command below). Open the app from the launcher. Back. | The same listing and id, then Listings. | process death | ✓ |
| 7 | My listings: Temporary: edit. Back. | Edit listing with its id and no bar, then My listings with the bar. | move 21, SCR8 Back | ✓ |
| 8 | My listings: Temporary: open listing, then Temporary: edit. Back. Back. | Edit listing, then Listing, then My listings. | moves 20, 30, SCR8 and SCR4 Back | ✓ |
| 9 | My listings. Back. | Listings. | SCR7 Back | ✓ |
| 10 | Profile. Back. | Listings. | SCR9 Back | ✓ |
| 11 | Listings: Temporary: create listing, Temporary: choose card, Temporary: use this card. Back. | Create listing, Pick card, Create listing again, then Listings. | moves 12, 15, 17, SCR5 Back | ✓ |
| 12 | Listings: Temporary: create listing, Temporary: publish. Back. | My listings with the bar, then Listings. | move 19, SCR7 Back | ✓ |
| 13 | My listings: Temporary: create listing, Temporary: publish. | My listings, and one Back goes to Listings. | move 22, move 19 | ✓ |
| 14 | Profile: Temporary: log out. Back. | Login, then the app closes. No listing shows. | move 10, C4.1, C4.2 | ✓ |
| 15 | Listings: double-tap Temporary: open listing fast. Back. | One Listing, and one Back reaches Listings. | dropUnlessResumed | ✓ |

Kill the process for row 6 (PowerShell, after Home):

```
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am kill com.danielfitoussi.swapcard
```

Run by: Daniel. Date: 19.12.2026. Commit: 78dbfae.

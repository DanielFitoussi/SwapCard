# Plan 3.2: navigation shell (T3.1; back behavior for C4.2, C4.3)

Branch `feature/navigation-shell`. Nothing in the project changes until you say to start. Then I save this to `docs/plans/T3-navigation-shell.md`.
Not blocking: "How are C3.2 (session no longer valid) and M5 (card source unreachable while the phone is online) triggered for a check?" This step does not use C3.2, M5.1 or M5.2.

## Decided
- All temporary move buttons; every label starts with "Temporary:".
- One `NavDisplay(entries = ...)` for both parts, and `docs/navigation.md` section 5 is updated in this step.
- The six dependencies are approved.

## Dependencies (versions only in `libs.versions.toml`)
- `androidx.navigation3:navigation3-runtime` 1.2.2: keys and back stacks.
- `androidx.navigation3:navigation3-ui` 1.2.2: `NavDisplay`.
- `androidx.lifecycle:lifecycle-viewmodel-navigation3` 2.11.1 (existing `lifecycleRuntimeKtx`): scopes later ViewModels to their entry.
- `androidx.lifecycle:lifecycle-runtime-compose` 2.11.1 (existing `lifecycleRuntimeKtx`): `dropUnlessResumed`, against double taps.
- `org.jetbrains.kotlinx:kotlinx-serialization-core` 1.9.0: `@Serializable` keys.
- Plugin `org.jetbrains.kotlin.plugin.serialization` 2.2.10: generates the key serializers.

## Files (code under `app/src/main/java/com/danielfitoussi/swapcard/`)
- New `navigation/`: `Keys.kt` (nine keys), `NavigationState.kt` (logged-out stack, three tab stacks, current tab, logged-in flag, all saved), `Navigator.kt`, `SwapCardApp.kt` (Scaffold, bar, entries).
- New placeholders: `auth/LoginScreen.kt`, `auth/SignUpScreen.kt`, `feed/FeedScreen.kt`, `listingdetails/ListingDetailsScreen.kt`, `createlisting/CreateListingScreen.kt`, `pickcard/PickCardScreen.kt`, `mylistings/MyListingsScreen.kt`, `editlisting/EditListingScreen.kt`, `profile/ProfileScreen.kt`.
- New `ui/PlaceholderScreen.kt`: the shared layout. Every screen is stateless and has `@ThemePreviews`.
- New `app/src/main/res/drawable/`: three own vector icons for the bar, so no icon library.
- Change `MainActivity.kt`, `app/src/main/res/values/strings.xml`, `app/build.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`.
- Change `CLAUDE.md`, one line: "The UI is English only and always left-to-right (supportsRtl="false"), with no Hebrew previews."
- Change `docs/navigation.md` section 5: one `NavDisplay(entries = ...)` for the logged-out stack and the tabs.
- Change `docs/ai-log.md`: one row.
- Delete `ui/theme/ThemeSample.kt`, `ui/theme/ThemeSampleItems.kt` and their strings.

## Navigator rules
- Log in or sign up: reset all stacks, show Feed. Log out or session end: reset all stacks, show Login.
- Back: pop; at the My listings or Profile root, go to Feed; at the Feed or Login root, the system exits.
- Switching tabs resets the tab you leave. Publish success, and later delete or "Back to my listings", land on the My listings root with the extra screens gone.

## Temporary buttons and when each is removed
- Step 4.4: "Temporary: choose card" (Create listing) and "Temporary: use this card" (Pick card; new in this list, move 17; you gave no step for it, so I assume 4.4).
- Step 5.1: "Temporary: log in" (Login, SignUp), "Temporary: create account" (Login) and "Temporary: log out" (Profile).
- Step 5.3: "Temporary: create listing" (Feed, My listings) and "Temporary: publish" (Create listing).
- Step 5.5: "Temporary: open listing", with a fake id (Feed, My listings).
- Step 5.6: "Temporary: edit" (My listings, Listing details).

## Tests (`app/src/test/.../navigation/NavigatorTest.kt`)
- `extra_logIn_leavesOnlyFeed`, `extra_signUp_leavesOnlyFeed`
- `c4_1_logOut_showsOnlyLogin`, `c4_2_backAfterLogOut_showsNoListing`
- `t3_1_openListing_keepsItsId`
- More `extra_` tests (section 4 and the moves have no SPEC id): back from SignUp, Login, Feed, ListingDetails, CreateListing, PickCard, EditListing, MyListings and Profile; tab switch resets; publish from either tab; session end.
- I break one back rule, see a test fail, and restore it. C4.3 is not unit tested: there is no network code yet.

## Order and checks
1. Dependencies and keys. 2. State, Navigator and tests. 3. Screens, strings, app shell; delete the sample. 4. The doc lines.
- Then `test`, `assembleDebug`, `lint`, `detekt`, an N1 to N7 check, and a run on the emulator.
- **Emulator only:** real Back exits or pops; the bar shows only on Feed, My listings and Profile; rotation and process death keep the stacks and listing id; double taps open one screen; light and dark look right.

## Not in this step
ViewModels, Metro, Firebase, real data, top bars and their arrows, the FAB, dialogs, and Back inside SCR6's Version choice.

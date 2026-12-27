# Plan: Log in and Sign up (C1.1–C1.3, C2.1–C2.3, C3, C4.1–C4.3, M1)

Approved on 27.12.2026, with the answers and changes below already worked in. Firebase Authentication comes in step 5.1, so accounts and the session are in memory.

## Decisions by the user
1. Checking session (C3.1), Session ended (C3.2) and Offline on launch (M1.2) are left to step 5.1, and are named as not built here and in docs/architecture.md.
   - Checking session: in memory there is no saved session, so nothing can produce the state.
   - Session ended: nothing can invalidate a session yet. The move to Login is built; the message is not.
   - Offline on launch: it needs network detection, which the app does not have. "No listing while logged out" is built and tested.
2. C3.2 is triggered by disabling the user in the Firebase console, then reopening the app. SPEC open question 2 records it as the planned trigger, to be verified in step 5.1; the question stays open. Step 5.1 also verifies that the app's reload on launch notices it.
3. The sample account `alex@example.com` owns the two sample listings and the profile "Alex Rivera", and accepts any non-empty password. A comment there says it is temporary and goes away in step 5.1. Wrong password (C2.2) is checked on an account made by Sign up.
4. "Show password" and "Hide password" go into EXPERIENCE.md for SCR1 and SCR2.
5. Two pull requests. PR 1 is the move to `ui/`; PR 2 is everything else.
6. SL7 needs no exception (it covers only SCR5, SCR6, SCR8). docs/standards.md gets the sentence "A password is never put in SavedStateHandle or other saved state."

## The two pull requests
- **PR 1:** the move of the field-message code to `ui/`, this plan and docs/ai-log.md. It changes no behaviour.
- **PR 2:** everything else, including every other docs change.

## Session: who owns "logged in"
- `SessionRepository` owns it: `userId: StateFlow<String?>`, `currentUserId(): String?`, `suspend logIn(email, password): Boolean`, `suspend signUp(name, email, password): Boolean`, `logOut()`. An IOException means no network.
- `NavigationState.isLoggedIn` only follows. New `auth/SessionViewModel` (`isSignedIn`); `SwapCardApp` calls `navigator.follow(signedIn)` in a `LaunchedEffect`. It does nothing when the value is unchanged, so a rotation keeps the stacks.
- The first value of `isSignedIn` is the repository's current value, never a fixed false.
- This departs from new-screen's "screen calls a lambda after the work": one place moves for log in, sign up, log out and a later session end, even if the screen has closed.
- After process death the saved flag can say logged in while the session is empty: neither `NavDisplay` nor the navigation bar is shown until both agree, so no listing flashes (M1).
- `follow` uses `showLoggedIn`/`showLoggedOut`, so every stack is cleared and Back shows no listing (C4.2).
- Callers of `currentUserId()`: View, Edit, Delete and Mark as sold compile unchanged (null owns nothing). Publish gets a `SignedOut` result (a `when`, to stay within ReturnCount); Create listing just stops publishing.
- Step 5.1 replaces `InMemorySessionRepository` with a Firebase one (auth listener, reload); screens and ViewModels stay.

## In-memory accounts and the name
- Sign up adds an account to a private map, lost when the process dies.
- Sign up is one repository call, `signUp(name, email, password)`, which raises `userId` last, after the name is stored. `SignUpUseCase` does not call `ProfileRepository`. Reason: the root leaves Sign up as soon as `userId` changes, its ViewModel is cleared, and a save still running would be cancelled with it.
- The name gets to the profile through `data/InMemoryProfileNames`, a class with `@Inject` and `@SingleIn(AppScope::class)` that holds the names by user id, seeded with "Alex Rivera". The session repository writes it, the profile repository reads it. No new `@Provides`: the two existing ones for session and profile take it as a parameter.
- Listing and profile repositories follow the session: a new account has an empty My listings, sees every other listing including the sample user's, and has its own name. Nobody signed in: empty lists.

## Rules (A4)
- `LogInUseCase`: email and password not empty. Results: `LoggedIn`, `EmptyField(field)`, `WrongDetails` (an unknown email and a wrong password are the same).
- `SignUpUseCase`: name not blank, email matches `x@y.z`, password at least 6. Results: `SignedUp`, `InvalidDetails(first wrong field)`, `EmailUsed`.
- Email and name are trimmed; the password never is. Email case is ignored.

## Password
- `domain/Password` is a data class whose `toString` hides the value, used in state, events and the repository.
- It lives only in the ViewModel: it survives a rotation and is lost on process death, as are name and email. Never in `SavedStateHandle`, `rememberSaveable` or a log. Show/hide is plain `remember` (a rotation hides it).
- Test and preview passwords are built as `"x".repeat(n)`; no test name contains one.
- Login's ViewModel stays alive under the logged-in part, so when a user signs in it cancels a log in still waiting and empties its form. Its state is dropped with its subscribers (`replayExpirationMillis = 0`), so an old form cannot show for a frame.

## States, events, lambdas
- One `LoginUiState(email, password, isLoggingIn, error, errorId, isErrorHandled)`: Content, Logging in, Wrong details, Invalid input, Offline. Empty and Permission denied cannot occur. Checking session and Session ended are step 5.1.
- One `SignUpUiState` with name added: Content, Creating account, Invalid details, Email already used, Offline.
- `LoginEvent`: EmailChanged, PasswordChanged, LogIn, ErrorHandled. `SignUpEvent`: NameChanged, EmailChanged, PasswordChanged, SignUp, ErrorHandled.
- `LoginScreen(uiState, onEvent, onCreateAccount, modifier)`, `SignUpScreen(uiState, onEvent, onBack, modifier)`.

## Messages and focus (decisions/0006)
- Invalid input / Invalid details: above the first wrong field, which gets focus.
- Email already used: above Email, focus Email.
- Wrong details: above Log in, not above a field, so it hints at neither. Offline: above the button. No focus move for these; the input is kept.
- A message stays until the next tap. Each failure raises `errorId`: focus and scroll run again, and `ErrorHandled` is sent before the scroll.
- PR 2 keys the card by `errorId`, so a repeated message is announced again, in `NoticedField` and the two new screens only. SCR5's field messages get it through `NoticedField`; SCR8 is not touched.
- `FieldNotice` cannot be used as is (tied to listing fields, its layout is private). Its `Noticed` moves to `ui/NoticedField` with a generic `ui/Notice`; `FieldNotice` wraps a `Notice`. `InlineError`, `LoadingIndicator`, `BackArrow` are reused.

## Keyboard, waiting, low window
- Name: words capitalised, Next. Email: Email keyboard, Next. Password: Password keyboard, Done submits.
- Autofill `contentType`: EmailAddress + Password (log in); PersonFullName, EmailAddress, NewPassword (sign up).
- Waiting: the button becomes "Logging in…" / "Creating your account…", the fields are disabled; the ViewModel ignores a second tap or Done. Log in hides "Create account" meanwhile.
- Back while waiting: Login exits the app; Sign up pops and cancels the call. With Firebase the account may still be created; the app then follows the session into the Feed. A late result never touches a closed screen.
- One `Column` with `imePadding` and `verticalScroll` holds the title (Login), fields, messages, spinner and buttons; only Sign up's top bar is fixed.
- On the emulator "Logging in…" flashes and Offline cannot occur in memory: both are covered by tests and previews only.

## Log out on Profile
- `ProfileEvent.LogOut` (replaces `ResetForm`): cancels the save, clears the form, calls `session.logOut()`. `onLogOut` is removed. It works offline (C4.3).
- Left over: the Feed, My listings and Profile ViewModels live on. They can show the old user's cached list or name for a frame before the new data arrives. The full cleanup is step 5.1.

## Gaps for step 5.1
- Checking session, Session ended and Offline on launch are not built.
- Accounts and session are not persisted, so C3.1 cannot pass.
- After process death the user is logged out, so the restore of SCR5, SCR6 and SCR8 cannot be seen on a phone. Check the restore again. The saved-state code and its tests stay.
- Firebase's listener raises the user as soon as the account is created: the Firebase `signUp` must hold `userId` back until the name is stored, and survive an account created without a name.
- The cleanup of the old user's cached data at log out, with the Room cache question (architecture.md open question 3).
- `isSignedIn` can be stale after more than 5 seconds in the background, so a session that ended there could show the old screen for a moment.
- The name stored by `signUp` needs its arrow in the architecture.md diagram.
- The Firebase `logIn` must raise `userId` last, after any other work it does: its caller is cancelled when `userId` changes, and work after that is skipped.
- A true result from the Firebase `logIn` must always come with that change, or "Logging in…" stays forever.
- Cancelling the wait does not cancel a sign-in already sent to Firebase, so an old log in could still succeed and replace a newer user.

## Files (under app/src/main/java/com/danielfitoussi/swapcard/)
PR 1:
- New: `ui/Notice.kt`, `ui/NoticedField.kt` (with `NoticedFieldPreview`).
- Changed: `listingform/FieldNotice.kt`, `listingform/ListingFormFields.kt`, `createlisting/CreateListingStates.kt`.
- Docs: `docs/plans/C1-M1-login-signup.md`, `docs/ai-log.md` (new row, and e7f64ff on the second "3.4 create-listing" row).

PR 2:
- New `domain/`: `Password.kt`, `AccountField.kt`, `LogInUseCase.kt`, `SignUpUseCase.kt`.
- New `data/InMemoryProfileNames.kt`.
- Changed: `domain/SessionRepository.kt`, `domain/PublishListingUseCase.kt`, `data/InMemorySessionRepository.kt`, `data/InMemoryListingRepository.kt`, `data/InMemoryProfileRepository.kt`, `createlisting/CreateListingViewModel.kt`, `ui/Notice.kt`, `ui/NoticedField.kt`.
- `auth/`: replace `LoginScreen.kt`, `SignUpScreen.kt`; new `LoginUiState.kt`, `LoginViewModel.kt`, `SignUpUiState.kt`, `SignUpViewModel.kt`, `SessionViewModel.kt`, `AccountFields.kt`, `PasswordInput.kt`.
- Profile: `profile/ProfileViewModel.kt`, `ProfileUiState.kt`, `ProfileScreen.kt`.
- `navigation/`: new `LoggedOutEntries.kt` (`viewModel {}`, `collectAsStateWithLifecycle`, no Navigator to screens); changed `SwapCardApp.kt`, `TabEntries.kt`, `Navigator.kt`, `ViewModelFactories.kt`.
- Wiring: `MainActivity.kt` and the factories `newLoginViewModel`, `newSignUpViewModel`, `newSessionViewModel`; `AppGraph` accessors `loginViewModel`, `signUpViewModel`, `sessionViewModel`.
- `ui/`: new `PreviewSurface.kt`, moved out of `PlaceholderScreen.kt`. The user deletes `PlaceholderScreen.kt` once it is unused (no `git rm`); its preview is removed first, so that `temporary_open_listing` can go.
- `app/src/main/res/`: `values/strings.xml`, new `drawable/ic_visibility.xml`, `ic_visibility_off.xml`.
- Strings added: "Email", "Password", "Log in", "Create account", "Logging in…", "Wrong email or password.", "Enter your email and your password.", "No network. Connect to log in.", "Show password", "Hide password", "Sign up" (button), "Creating your account…", "Check your details. Enter a name, a valid email and a password of at least 6 characters.", "This email is already used. Log in instead.", "No network. Connect to sign up." The name field reuses `profile_name_label`; the titles exist.
- Strings removed: `temporary_log_in`, `temporary_create_account` (only the two placeholders), `temporary_open_listing` (only the placeholder's preview).

## detekt (limits: 5 parameters, 6 for constructors, 11 functions per file or class, 2 returns)
- `EmailField(value, onValueChange, enabled, modifier)` 4; `PasswordField(input, onValueChange, onDone, modifier)` 4; `NoticedField(notice, content)` 2; use cases' invoke 2 and 3; `signUp` 3; largest new constructor 2.
- Functions: `LoginScreen.kt` 9 (screen, form, submit, preview helper, 5 previews); `SignUpScreen.kt` 9; `AccountFields.kt` 4; `NoticedField.kt` 2; each new ViewModel at most 7; `Navigator` 10; session interface and fake 5.
- One class per same-named file (MatchingDeclarationName); long forms are split (LongMethod).

## Tests (TC1, TC3: each seen failing; a ViewModel test by breaking the ViewModel)
PR 1 adds no test: it only moves composable code, which has no unit test.

PR 2:
- `LogInUseCaseTest`: c2_1_correctDetails_logsIn, c2_2_wrongDetails_isRefused, c2_2_emptyEmail_isNotSent, c2_2_emptyPassword_isNotSent, extra_emailIsTrimmed_passwordIsNot.
- `SignUpUseCaseTest`: c1_1_validDetails_signsUpWithTheName, c1_2_blankName_isInvalid, c1_2_badEmail_isInvalid, c1_2_fiveCharacters_isInvalid, c1_2_sixCharacters_isValid, c1_3_usedEmail_isRefused, extra_nameAndEmailTrimmed_passwordNot.
- `LoginViewModelTest`: c2_1_logIn_sendsDetails_thenForgetsThem, c2_2_wrongDetails_keepsInput, c2_2_emptyEmail_pointsAtEmail, c2_2_emptyPassword_pointsAtPassword, c2_3_noNetwork_showsOffline, extra_waiting_showsLoggingIn, extra_secondTap_callsOnce, extra_sameErrorTwice_hasNewId, extra_errorHandled_isRemembered, extra_signedInElsewhere_forgetsForm, extra_signedInElsewhere_oldLogInIsDropped, extra_signedInWhileHidden_oldFormIsNotShownAgain.
- `SignUpViewModelTest`: c1_1_signUp_sendsDetails, c1_2_invalid_pointsAtTheField, c1_3_usedEmail_pointsAtEmail, extra_noNetwork_showsOffline, extra_waiting_showsCreating, extra_secondTap_callsOnce, extra_sameErrorTwice_hasNewId, extra_errorHandled_isRemembered.
- `SessionViewModelTest`: extra_startsWithRepositoryValue (a signed-in repository, read before anything collects, so it fails when the first value is a fixed false), c2_1_logIn_isSignedIn, c4_1_logOut_isSignedOut.
- `NavigatorTest`: extra_followSignedIn_showsFeed, c4_2_followSignOut_backShowsNoListing, extra_followSameValue_keepsStacks.
- `InMemorySessionRepositoryTest`: c1_1_newAccount_isSignedIn, c1_1_nameIsStoredWhenUserIdChanges, c1_3_sameEmailOtherCase_isRefused, c2_2_wrongPassword_isRefused, c2_2_unknownEmail_isRefused, c4_1_logOut_hasNoUser, c2_1_newAccount_logsInWithItsPassword, extra_sampleAccount_refusesEmptyPassword.
- `InMemoryListingRepositoryTest`: c5_2_newAccount_hasNoOwnListings, m1_1_signedOut_hasNoListings. `InMemoryProfileRepositoryTest`: extra_newAccount_hasItsOwnName, extra_signedOut_hasNoNameAndSavesNothing.
- `PasswordTest`: extra_toString_hidesValue. `ProfileViewModelTest`: c4_1_logOut_signsOutAndForgetsTyped, c4_3_logOut_needsNoNetwork (they replace the ResetForm tests).
- `PublishListingUseCaseTest`: extra_signedOut_publishesNothing; `CreateListingViewModelTest`: extra_signedOut_stopsPublishing. `testing/FakeSessionRepository.kt` records its arguments and has a gate.
- Previews (`@ThemePreviews`): Login{Content, LoggingIn, WrongDetails, InvalidInput, Offline}Preview; SignUp{Content, Creating, InvalidDetails, EmailUsed, Offline}Preview; AccountFieldsPreview.

## Order
- PR 1: the move; test, build, detekt, lint.
- PR 2: domain, data, session, root follow, Profile and both screens together (the placeholders' event names clash, REVIEW_LOG 38); test, build, detekt, lint.

## Docs (PR 2)
- `docs/architecture.md`: status, what is not built (the three states, and the restore gap with "check the restore again" for step 5.1), `ui/`, the arrows of the diagram.
- `docs/navigation.md`: sections 2 and 5 checked against `follow()` and updated where they no longer match.
- `docs/standards.md`: the password sentence in SL7. `SPEC.md`: Account status "in progress", and the planned trigger in open question 2. `docs/ux/EXPERIENCE.md`: decision 4. `docs/ai-log.md`: the PR 2 result.

## Emulator checks (the user)
- PR 1: the field messages on SCR5 behave as before; SCR8's fields look as before.
- PR 2: C1.1–C1.3, C2.1, C2.2, C4.1–C4.3, M1.1; rotation; landscape with the keyboard at 200% on both screens.

# Plan: Room 3 behind the listing and profile repositories (T5.2, T5.5)

Approved on 30.12.2026, with the user's answers in it. One PR, on `feat/room-listings-profiles`. Screens, ViewModels, navigation and `domain/` do not change.

## Decided by the user
1. **Dependencies:** the six in the next section are approved.
2. **Sample listings:** a new database starts with today's five, inserted once when the database file is created. A deleted sample stays deleted after a restart. They go away with Firestore.
3. **Log out:** it does not empty the two tables yet (decision 0011 says it does). There is no server to load the listings from again, so log out would destroy them. It starts in stage 5; until then the session hides them (M1.2).
4. **Backup:** `allowBackup="false"` may not stop a phone-to-phone transfer on Android 12+ on some phones. So `data_extraction_rules.xml` also excludes all app data from device transfer, and `backup_rules.xml`, which nothing would use, is deleted.

## Versions and new dependencies
The official release page lists **Room 3.0.3** as the latest stable (9.9.2026). 3.1.0 is only a release candidate, so it is not used.
- `androidx.room3:room3-runtime` 3.0.3: the database.
- `androidx.room3:room3-compiler` 3.0.3, through `ksp`: generates the DAO code.
- Plugin `androidx.room3` 3.0.3: exports the schema to `app/schemas/`, which is committed.
- Plugin `com.google.devtools.ksp` 2.3.16: required by Room 3. It needs Kotlin 2.2.10 or newer; we have exactly 2.2.10.
- `androidx.sqlite:sqlite-framework` 2.7.1: holds `AndroidSQLiteDriver`. Room 3.0.3 already brings this version; we declare it because we import it.
- `org.robolectric:robolectric` 4.18.1, tests only.
- No existing version changes. `room3-testing` waits for the first migration (D3).
- **Not proven when the plan was written:** Robolectric with our SDK 37 and Java 25. Slice 1 tries it first. If SDK 37 fails, the tests are pinned to a lower SDK and that is reported.

## After a restart
- The app opens on Log in, because the session is in memory (C3.1 waits for step 5.1).
- **Sample account** (`alex@example.com`, any password): its id is fixed, so its listings, edits and name are all back.
- **An account the user signed up:** it is gone, and logging in to it is refused. Signing up again with the same email works but gives a new id.
- **So something is left that no account owns:** that account's listings and profile row. Its unsold listings show in everyone's Feed under the old name, and nobody can edit or delete them. They are left; clear the app's data before step 5.1.

## Design
- Two entities with exactly the SPEC.md columns. `createdAt` is a Long in milliseconds, enums are stored by name as TEXT (D5), and mappers turn rows into `domain/` models (D4).
- `cardId` is saved from now on. `cardImageUrl`, `photoUrl` and `pictureUrl` stay null until their steps.
- The seller's name is read from `profiles`, so a rename now also shows on old listings, as SPEC.md intends.
- The Feed leaves out own and sold listings in the query. Order: `createdAt` descending, then `id`.
- **Failures:** Room throws `SQLException`, but the interfaces promise `IOException`. One helper in `data/local/` converts it, for reads and writes, so the existing error states show instead of a crash (D7, K3).
- **Sign up** writes the name to Room before the account and the user id. If that fails, the email is not taken.
- **Running work:** closing a screen cancels its call. A single write is either saved or not, never half. If Create listing closes just as the row is saved, the listing is there but "Listing published." may not show.

## Files
Main code, under `app/src/main/java/com/danielfitoussi/swapcard/`:
- New `data/local/ListingEntity.kt`, `ProfileEntity.kt`: tables and mappers; data; A7, D4, D5, K6.
- New `data/local/ListingDao.kt`, `ProfileDao.kt`: `suspend` or `Flow` only; data; D2, L5.
- New `data/local/SwapCardDatabase.kt`: version 1 and its builder with `AndroidSQLiteDriver`, no destructive migration; data; D1, D3.
- New `data/local/SampleData.kt`: the five listings and three profiles, with card ids checked on TCGdex; data; D5.
- New `data/local/DatabaseFailures.kt`: the exception helper; data; D7, K3.
- New `data/ListingRepositoryImpl.kt`, `ProfileRepositoryImpl.kt`; data; A5, D6.
- Changed `data/InMemorySessionRepository.kt`: only where sign up stores the name; data; A5.
- Changed `di/AppGraph.kt`, `di/SwapCardApplication.kt`: the graph receives the application Context and builds the one database; di; A1, A5, D1.
- Deleted: `InMemoryListingRepository.kt`, `InMemoryProfileRepository.kt`, `InMemoryProfileNames.kt`, and the first two's tests.

Build and resources: `gradle/libs.versions.toml`, both `build.gradle.kts` files (Never-2), `app/schemas/` (new), `AndroidManifest.xml`, `res/xml/data_extraction_rules.xml`, and `res/xml/backup_rules.xml` deleted.

Docs:
- `docs/architecture.md`: status, graph, and log out not emptying Room yet.
- `docs/standards.md`: D4 names its test; the D8 test moves from step 4.2 to the Firestore stage.
- `SPEC.md` and decision 0011: the "backup is still on" sentences, and when log out starts emptying Room.
- `docs/ai-log.md`: 26d0b40 (PR #32) on the "4.1 skill-lessons" row, and a new row for this step.
- `REVIEW_LOG.md`, entry 85, last: files read with Bash again, as the user asked (repeats 78).

## Tests (real SQLite with Robolectric, each seen failing once, one break at a time)
- Slice 1, `data/local/SwapCardDatabaseTest.kt`: `extra_everyColumn_isStored`, which proves the setup.
- `ListingRepositoryImplTest`:
  - `t5_2_reopenedDatabase_keepsListings` (a file is closed and opened again), `t5_2_deletedSample_staysDeletedAfterReopen`
  - `m4_1_publish_isFirstInMyListings`, `m6_2_feed_isNewestFirst`, `c5_1_myListings_areOnlyMine`, `c5_2_newAccount_hasNoOwnListings`
  - `c6_1_update_reachesDetailsAndBothLists`, `c7_1_delete_removesListing`, `m7_2_deletedListing_isNull`
  - `s1_1_soldListing_staysInMyListings`, `s1_2_soldListing_leavesTheFeed`, `m1_1_signedOut_hasNoListings`
  - `extra_rename_showsOnOldListings`, `extra_publishedShown_clearsFlag`
  - `extra_failedWrite_isIOExceptionAndChangesNothing`, `extra_failedRead_isIOException`
- `ProfileRepositoryImplTest`: `c8_1_reopenedDatabase_keepsName`, `c8_3_failedSave_keepsOldName`, `extra_newAccount_hasItsOwnName`, `extra_signedOut_hasNoNameAndSavesNothing`.
- `InMemorySessionRepositoryTest`: moved to the real database, plus `extra_nameNotSaved_emailStaysFree`.
- `ArchitectureTest`: only `data/` and `di/` may import `androidx.room3`, `androidx.sqlite` or `androidx.datastore`. This covers screens, ViewModels and `domain/`.
- The `extra_` tests cover storage details and failures that have no check id. A shared `testing/TestDatabase.kt` opens the databases.

## Slices
1. Dependencies, entities, DAOs, database and schema, with one Robolectric test that proves the setup.
2. Both repositories, the samples and the failure helper, with their tests.
3. Session, graph and deletions: the app now uses Room.
4. Manifest, ArchitectureTest and docs, then REVIEW_LOG.
- After each slice: test, assembleDebug and all detekt tasks; lint at the end. Then the reviewer agent. No commit or push.
- detekt: an edit is passed to the DAO as one small class, not six parameters; sample rows are constant SQL, so there are no magic numbers. Generated Room code must stay out of detekt; checked in slice 1.

## On the emulator (what the user does, and should see)
"Restart" means `adb shell am force-stop com.danielfitoussi.swapcard`, then open the app.
1. **First start:** clear the app's data, log in as `alex@example.com`. Feed: Charizard, Pikachu, Eevee. My listings: Blastoise, and Snorlax as sold.
2. **T5.2, own listings:** publish a card, edit Blastoise's price, restart, log in as alex. Both changes are there.
3. **T5.2, airplane mode:** turn it on, restart, log in as alex. Feed and My listings still show. No images until step 4.4.
4. **C7.1, S1.1:** delete Snorlax, mark Blastoise as sold, restart, log in. Snorlax is still gone and Blastoise is still sold.
5. **C8.1, name only:** change the name, restart, log in. Profile shows the new name.
6. **Ownerless listing:** sign up as Sam, publish, restart. Sam's login is refused. As alex, Sam's listing is in the Feed with no Edit or Delete.
7. **M1.2, C4.2:** log out, then press back. No listing shows.
8. **Backup off:** `adb shell dumpsys package com.danielfitoussi.swapcard`. The app's flags have no `ALLOW_BACKUP`. This command was not tried when the plan was written.

## Emulator results (30.12.2026, Medium Phone API 37)
- **Passed, checks 2 to 7, by the user:** T5.2 for listings (a published card and an edited price are there after a restart, and both lists show after a restart in airplane mode), C7.1 and S1.1 (a deleted and a sold listing stay that way), C8.1 for the name, the listing with no owner (Sam's login is refused, and alex sees the listing without Edit or Delete), M1.2 and C4.2 (no listing after log out and back).
- **Passed, check 8, with dumpsys:** the app's flags have no `ALLOW_BACKUP`. A transfer to another phone was not tried.
- **Check 1, on the slice 3 build:** the user saw Eevee as Jungle · Normal in the Feed, and a copy of `swapcard.db`, read on the computer, held the five samples and three profiles. The user did not report the rest of the first screens separately.
- **Found on the way:** the Feed first showed Eevee as Reverse, because the emulator still had a build from before Room. `installDebug` fixed it; no code changed.
- **Not covered:** images after a restart (step 4.4), the picture in C8.1, and C7.1 on a second phone (stage 5).

## Changed while building
- **Robolectric:** with no setting it ran the tests on Android 7.0 (API 24), found by the reviewer agent. The new `app/src/test/resources/robolectric.properties` sets SDK 37, and the database tests pass on it with Java 25 on the user's computer. TC3 rounds 1 to 19 ran before this, on API 24. Not run in CI yet.
- **The sample Eevee** is Normal, not Reverse: TCGdex lists that Jungle card only as Normal. Decided by the user.
- **More tests:** `c4_2_logOut_emptiesTheShownLists`, `extra_publishTwice_givesTwoListings`, `extra_sellerWithoutProfile_hasEmptyName`, and `extra_failedRead_isIOException` for profiles.
- **`c1_1_nameIsStoredWhenUserIdChanges`** became `c1_1_signUp_savesTheName`: with a real database the old test could pass with the wrong order. `extra_nameNotSaved_emailStaysFree` proves the order.
- **ArchitectureTest:** one new rule for `data/` and `di/` replaces the two older checks for `androidx.room.`.
- **Lint:** one new warning (`DataExtractionRules`), because `fullBackupContent` is gone. It is for Android 11 and older, where `allowBackup="false"` already turns backup off.
- **TC3:** one round in slice 1, then rounds 1 to 22, each file compared with `cmp` after its restore. Every new test was seen failing for its own reason.

## Not in this step
DataStore and bookmarks, Firestore, accounts and session (5.1), images (4.4), the add-room-entity skill (4.3).

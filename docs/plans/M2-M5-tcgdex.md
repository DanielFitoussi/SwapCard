# Plan: card search from TCGdex (M2, M3, M5; also C9.1, C9.2, T4.1, M4.5)

Approved on 30.12.2026, with the user's answers in it. PR 1 is built on `feat/tcgdex-client`; PR 2 needs a new branch from the user.

## Decided by the user
1. **Which failure is "No network"?** The lecture's rule (lecture 8, slide 36), with one exception.
   - "No network" (a plain `IOException`): no address found, a time-out of any kind, a connection that drops, and any other `IOException`.
   - "Card source unreachable" (`CardSourceUnreachableException`): a refused connection, a 4xx or 5xx answer, a web page, unreadable JSON.
   - **Our exception to the lecture:** a refused connection. The lecture counts it as offline, like every other `IOException`. Here it is "unreachable", because M5 must be possible to trigger: the proxy command in SPEC.md open question 2 makes the phone refuse the connection while it is online.
   - Checked in Ktor 3.3.0: `ConnectTimeoutException` is a subclass of `java.net.ConnectException`, and the Android engine throws it for a connect time-out. So a time-out is told apart before a refused connection, and it stays "No network".
   - The proxy is confirmed on the emulator in PR 2. Whether it also stops Firestore can only be checked once Firestore exists.
2. **The set list fails but the search works.** The whole search fails, with the existing "Could not reach the card source." and Retry, or the Offline text. A result without its set cannot meet M2.1. The failed list is not kept, so Retry asks again.
3. **SCR6 states for loading more**, the same pattern as SCR3:
   - Loading more: the results stay, then a spinner with "Loading more…".
   - Load more failed: the results stay, then "Could not load more cards." and "Retry", for no network and unreachable alike.
   - End of the results: no text.

## Tested on the real API (30.12.2026)
- **The server can filter Pocket out.** `set.id=neq:<id>`, repeated once per Pocket set, gave 230 of 246 Pikachu: all 16 Pocket cards gone, all 46 cards without an image kept. Filtering by series returned nothing, and joining the ids with `|` had no effect.
- **Pages stay full.** With that filter, pages 1 and 2 had 20 cards, page 12 had 10, page 13 was `[]`. So the app does not need to top up pages.
- The Pocket ids come from `/series/tcgp`, loaded once together with `/sets`, so a new Pocket set needs no app update. If this request fails, it counts as answer 2.
- In a sample of 76 physical Pikachu cards, every card had Normal, Holo or Reverse. A card with none would show an empty Version choice; that stays as it is.

## Design
- `search(name, page)` returns `CardPage(cards, hasMore)`. `hasMore` means the server sent 20 cards.
- A 404 on a card gives null from `card()` and no versions from `variants()`, as the interface already says. A 404 anywhere else is "unreachable".
- A card whose set is not in the loaded list (a set released while the app is open) is left out until the app restarts, never shown with a wrong set.
- **Running work:** a new search cancels the old search and any loading more. A cancelled set-list load is dropped, and the next search starts it again. Opening a card does not stop loading more.
- **Restore (SL7):** a chosen card may now be on page 2 or later. If page 1 does not have it, it is asked for by id, so it is not forgotten.

## Dependencies and permission
- Ktor 3.3.0: `ktor-client-core` (the client), `-android` (the engine), `-content-negotiation` and `ktor-serialization-kotlinx-json` (JSON to DTOs); tests only: `ktor-client-mock`.
- Coroutines 1.9.0 → 1.10.2: Ktor would raise it anyway, and `coroutines-test` must match. Kotlin 2.2.10 and serialization 1.9.0 already match Ktor's own files.
- `INTERNET`, a normal permission with no dialog (L3), added in PR 2, where it is first used.

## PR 1 files: the client (app behaviour unchanged)
- `gradle/libs.versions.toml`, `app/build.gradle.kts`: the dependencies. Never-2.
- `data/remote/TcgdexDtos.kt`, data: the JSON types. D4, K2, K5.
- `data/remote/AppHttpClient.kt`, data: builds the client from an engine, so tests use the same settings: base URL, `expectSuccess`, 5 s and 10 s, `ignoreUnknownKeys`. D1, D7.
- `data/remote/TcgdexApi.kt`, data: the four requests, and the one place that turns failures into the two kinds. D2, D7, K3, L5.
- `data/CardRepositoryImpl.kt`, data: maps to `Card`, keeps the sets in memory. A7, D4, D6.
- `domain/CardRepository.kt`, `domain/Card.kt`, domain: the page parameter and `CardPage`. A7, K2.
- `data/InMemoryCardRepository.kt`, data (A7), and `pickcard/PickCardViewModel.kt`, ViewModel (A2): adapted to the new signature, page 1 only.
- `di/AppGraph.kt`, di: one `HttpClient`; the app still gets the in-memory cards. A5, D1.
- Tests: `FakeCardRepository.kt` and `InMemoryCardRepositoryTest.kt` adapted; new `data/CardRepositoryImplTest.kt`.
- Docs: SPEC.md first (M2.4 and the "What is cached" row), then `architecture.md`, `standards.md` (D7 names the real test; D4 stays planned for 4.2), and `ai-log.md` (this session's row, and c631e4c (PR #29) on the 4.0 data-rules row).
- New check: **M2.4** "I search Pikachu, scroll to the end, and see no card from a Pokemon TCG Pocket set (for example Genetic Apex)."

## PR 2 files: Pick card and publishing
- **Decided by the user after PR 1:** the set list (`/sets`) is loaded as soon as Pick card opens, and that one request gets 20 s, because it took 1.6 to 10.1 s on 30.12.2026. Every other request keeps 10 s. This is our decision, not lecture 8: slide 34 has one 10 s limit for all requests.
- `AndroidManifest.xml`: `INTERNET`. L3.
- `di/AppGraph.kt`, di: `CardRepositoryImpl` replaces the in-memory one. A5, D1.
- Deleted: `data/InMemoryCardRepository.kt` and its test, which nothing uses any more.
- `pickcard/PickCardUiState.kt`, UiState: `Found` gains `more` (Idle, Loading, Failed, End), plus a `LoadMore` event for scrolling and Retry. K2, SL2.
- `pickcard/PickCardViewModel.kt`, ViewModel: loading more and the restore. A2, A3, SL7.
- `pickcard/PickCardStates.kt`, screen, and new `pickcard/PickCardResults.kt`, screen: the result rows move out (detekt's limit of 11 functions), with the two new rows, previews `PickCardLoadingMorePreview` and `PickCardLoadMoreFailedPreview`, and the scroll trigger near the end. SL1, SL3, SL4, SL5, SL6, U3, U11.
- `strings.xml`: `pick_card_loading_more`, `pick_card_load_more_failed`. U3.
- Create listing and `PublishListingUseCase` need no change: they already tell the two failures apart and ask the source before publishing.
- Docs: `EXPERIENCE.md` first and `wireframes.html` (answer 3), `architecture.md`, `ai-log.md`, and SPEC.md question 2 only after the user's emulator check.
- **From the review of PR 1:**
  - "No match" shows only when the page is empty and `hasMore` is false. A full page with only unknown sets comes back empty with `hasMore` true, so the ViewModel looks at `hasMore` and asks for the next page.
  - SPEC.md, "What is cached": the set list row changes from "loaded at the first card search" to "loaded when Pick card opens".
  - A test for a cancelled set-list load: nothing is kept, and the next search asks for the list again.
  - Check whether an answer that keeps trickling can take longer than 10 s in total on the Android engine. The request limit does not end an answer that has started, and the socket limit only counts silence.

## Tests (each seen failing once, TC3)
- PR 1, MockEngine, through the repository:
  - `m2_1_search_givesNameAndSet`, `m2_2_noMatch_isEmptyPage`, `m2_4_search_leavesOutEveryPocketSet`, `m3_1_variants_offerOnlyListedVersions`
  - "No network": `m4_5_noNetwork_isOffline`, `m4_5_slowAnswer_isOffline` and `m4_5_answerThatStops_isOffline` (both in virtual time), `m4_5_connectTimeout_isOffline`, `m4_5_droppedConnection_isOffline`
  - "Unreachable": `m5_1_refusedConnection_isUnreachable`, `m5_1_status500_isUnreachable`, `m5_1_webPage_isUnreachable`, `m5_1_brokenJson_isUnreachable`
  - `extra_search_asksForItsPage`, `extra_fullPage_hasMore`, `extra_shortPage_isTheLast`, `extra_unknownSet_isLeftOut`, `extra_missingImage_isRead`
  - `extra_sets_areAskedOnce`, `extra_setsFail_searchFails_thenAsksAgain`
  - `extra_unknownCard_isNull`, `extra_unknownCard_hasNoVersions`, `extra_card_givesItsSet`
- PR 2, `PickCardViewModelTest`:
  - `c9_1_loadMore_keepsCardsAndShowsLoading`, `c9_2_loadMoreFails_keepsCards`, `c9_2_retryMore_addsCards`
  - `extra_loadMore_twice_asksOnce`, `extra_lastPage_asksNoMore`, `extra_newSearch_dropsLoadingMore`, `extra_sameCardTwice_isShownOnce`
  - `extra_restore_cardOnLaterPage_reopens`, `extra_restore_cardRequestFails_thenRetry_reopens`
- The `extra_` tests cover paging, memory and restore, which have no check id.

## Slices, and checks only the user can run
- PR 1: dependencies → SPEC and the `search` signature → client, API and repository with tests → graph and docs.
- PR 2: EXPERIENCE → UiState, ViewModel and screen with tests → graph, permission and deletions → docs.
- After each slice: test, assembleDebug and all detekt tasks; lint at the end of each PR. New files are checked against detekt's limits before they are written (at most 2 `throw`s per function, 11 functions per file).
- Emulator, PR 2: M2.1 (name and set only), M2.2, M2.4, M3.1, M4.5 and Offline in airplane mode, M5.1 and M5.2 with the proxy, C9.1 on a slow network, loading more and its Retry, landscape with the keyboard at 200% font.
- Emulator, PR 2, one more: airplane mode turned on right after a search. It may show "card source unreachable" instead of "No network", because Java uses the same exception for an unreachable network as for a refused connection.
- Not in this work: images (4.4), so the image part of M2.1 stays unmet.

## Changed while building PR 1
- **A third time limit:** 10 s without data (`socketTimeoutMillis`). On the Android engine the request limit does not end an answer that starts and then stops: a probe waited until the server closed, and the engine's own limit is 100 s. This limit is our addition to slide 34, not taught in the lecture.
- `m4_5_answerThatStops_isOffline` uses the engine's exception instead of virtual time. New: `extra_everyRequest_hasItsTimeLimits` and `m5_1_cardStatus403_isUnreachable`.
- `PickCardViewModelTest.kt` changed too: it checks that page 1 is asked for.

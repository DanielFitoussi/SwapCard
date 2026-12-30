# Plan: official card images with Coil (M2.1, M7.1, T5.3; image part of C11.1)

Approved on 30.12.2026, with the user's answers in it. One PR on `feat/card-images`. The user commits and pushes.

## Decided by the user
1. **Dependencies:** the two lines below, at Coil 3.3.0.
2. **SCR3 and SCR7:** the thumbnail is the official card image, `low.webp`, with the same loading, error and no-image states. The plan had recommended waiting for the seller's photo.
3. **ImageLoader:** built in the Metro graph, and added to the text of D1.
4. **Docs:** the picture states below go into EXPERIENCE.md, which had none.

## 1. Version and dependencies
- The official release page lists 3.7.0 (8.12.2026) as the latest stable. It is built with Kotlin 2.5; ours is 2.2.10, and Kotlin does not promise to read libraries that much newer.
- 3.3.0 is built with Kotlin 2.2.0 and coroutines 1.10.2, which fit ours. 3.4.0 already brings Kotlin 2.3.10. Raising Kotlin also affects KSP and Metro, so it would be its own PR.
- New: `io.coil-kt.coil3:coil-compose` 3.3.0 (`AsyncImage`) and `io.coil-kt.coil3:coil-network-okhttp` 3.3.0 (the network; brings OkHttp 4.12.0). No plugin, no test library, no new permission in our manifest.
- Not proven when the plan was written: that 3.3.0 builds with our AGP 9.5.3. Slice 1 tries it first; if it fails, stop and ask.

## 2. Screens and states
- **SCR3, SCR6, SCR7:** a thumbnail beside the texts, 48 dp wide as in the wireframes, described by the card name.
- **SCR4, Listing details:** replaces the official image's grey box. The seller's photo and picture stay grey boxes.
- **Loading:** a plain `surfaceVariant` box. **Error** and **no image:** the same box with a card icon in a theme colour (U1). The box keeps its size, so nothing jumps.
- Descriptions stay as EXPERIENCE.md has them, also over the icon. A failed image has no Retry; it is asked for again when the screen reopens.
- SCR5 and SCR8 show the card as text only. SCR6's version choice has no image and changes in the next PR.

## 3. Image size
- TCGdex sends an address without size or ending. Room keeps it as sent, and the UI adds the ending.
- **SCR3, SCR6, SCR7: `low.webp`** (245x337, 20 KB for Charizard): enough for 48 dp, and lists show many.
- **SCR4: `high.webp`** (600x825, 77 KB): half the screen is about 480 px wide on the emulator, so low would blur.
- The two sizes are cached apart: a listing never opened online shows its thumbnail offline, but the icon on SCR4.
- WebP is the format TCGdex recommends.

## 4. The one ImageLoader
- D1 covered only the database and the Ktor `HttpClient`. Its reason, one shared copy, fits here too, and A5 has Metro pass dependencies in. D1 now names the ImageLoader.
- `AppGraph` builds it once, and `SwapCardApplication` hands it to Coil (`SingletonImageLoader.Factory`), so every `AsyncImage` uses it. Coil's default would also give one loader, but outside the graph.
- Cache limits stay Coil's: on disk 2% of the storage, between 10 and 250 MB. Coil 3 saves every answer whatever the server's cache headers say.
- OkHttp is a second network client, for images only; D1's "one Ktor `HttpClient`" still holds. Slice 1 confirms its time limits (D7).

## Files (main code under `app/src/main/java/com/danielfitoussi/swapcard/`)
- `gradle/libs.versions.toml`, `app/build.gradle.kts`: the two lines. Never-2.
- `di/AppGraph.kt`, `di/SwapCardApplication.kt`, di: the loader. A1, A5, D1.
- `data/remote/TcgdexDtos.kt`, `data/CardRepositoryImpl.kt`, data: read `image`, which is absent for some cards. D4, K5.
- `domain/Card.kt`, `domain/Listing.kt`, domain: a nullable image address with no default, so the compiler finds every caller. A7, K1.
- `data/ListingRepositoryImpl.kt`, `data/local/ListingEntity.kt`, data: save it and map it back. The column exists, so no new database version. D3, D4.
- `data/local/SampleData.kt`, data: image addresses for the five samples; TCGdex has all five.
- New `ui/CardImageSize.kt` (size and address ending) and `ui/CardImage.kt` (the shared image, with previews), ui. U1, U11, U12.
- `feed/ListingRow.kt`, `mylistings/OwnListingRow.kt`, `pickcard/PickCardResults.kt`, `listingdetails/ListingDetailsContent.kt`, screens: use it. SL1, SL5.
- Previews that build a `Card` or a `Listing`: `pickcard/PickCardVersions.kt`, `createlisting/CreateListingPreviews.kt`, `editlisting/EditListingStates.kt`. U11.
- New `res/drawable/ic_card_image.xml`: the icon.
- `SPEC.md`: which screens read `cardImageUrl`, and that it is the address without size. `docs/ux/EXPERIENCE.md`: the picture states, and the thumbnails of SCR3 and SCR7.
- `docs/architecture.md`: `ui/` may import Coil, and the "no images" status. `docs/standards.md`: D1.
- `docs/ai-log.md`: b6f4c90 (PR #33) on the "4.2 room" row, and a new row.

## Tests (each seen failing once, one break per round, TC3)
- `CardRepositoryImplTest`: `m2_1_search_givesImage`, `m2_1_cardById_givesImage` (the restore path), `extra_missingImage_isRead` now expects null.
- `ListingRepositoryImplTest`: `m2_1_publish_savesCardImage`, `m7_1_cardWithoutImage_isNull`, `t5_3_reopenedDatabase_keepsImageAddress`, `t5_3_feed_hasCardImages` (SCR3), `t5_3_myListings_haveCardImages` (SCR7). The last two also check the addresses of the samples.
- New `ui/CardImageSizeTest.kt`: `extra_low_addsLowWebp`, `extra_high_addsHighWebp`, `extra_noAddress_staysNull`. The endings have no check id.
- `ArchitectureTest`: new rule, only screens, `ui/` and `di/` import Coil (images only).
- Adapted: `FakeCardRepository.kt`, `FakeListingRepository.kt`, `FeedViewModelTest.kt`, `MyListingsViewModelTest.kt`, and other tests that build a `Card`. Loading, error and cache are checked on the emulator only.

## Slices
1. SPEC and EXPERIENCE, then the dependencies, the loader in the graph and a build check.
2. The address from TCGdex to Room, samples, tests.
3. `CardImage`, then SCR6, SCR4, SCR3 and SCR7, with previews.
4. The other docs.
- After each: test, assembleDebug and all detekt tasks; lint at the end, then the reviewer agent.
- detekt: `PickCardResults.kt` and `ListingDetailsContent.kt` have 10 functions each and gain none; the enum gets its own file for the file-name rule; both test classes stay well under LargeClass.
- Running work: closing a screen or scrolling a row away cancels its image request; publishing does not wait for an image.

## 5. On the emulator: what the user does, and should see
1. **Start clean:** `installDebug`, then clear the app's data, because samples are added only to a new database. Log in as `alex@example.com`.
2. **SCR3, Feed:** Charizard, Pikachu and Eevee each show their own card as a thumbnail.
3. **SCR7, My listings:** Blastoise and the sold Snorlax each show their own card as a thumbnail.
4. **M7.1:** open Charizard, then Blastoise. Both official images show; the seller's photo stays grey.
5. **M2.1:** search Pikachu: thumbnails show, and the two promo Pikachu can be told apart. Publish one with an image: its thumbnail is on My listings. Open it: the same picture, larger.
6. **No image:** search "Pikachu with Grey Felt Hat" (no image on TCGdex on 30.12.2026). The card icon shows there, and after publishing it on My listings and Listing details. No crash.
7. **T5.3, C11.1:** turn on airplane mode, run `adb shell am force-stop com.danielfitoussi.swapcard`, open the app and log in as alex. Every thumbnail seen before is still on the Feed and My listings. Charizard, Blastoise and the published card still show their images when opened.
8. **Error:** still offline, open Eevee, never opened before: its thumbnail shows on the Feed, but Listing details shows the card icon. Go back online and reopen it: the image loads.
9. **Error on the lists:** clear the app's data in airplane mode and log in as alex: both lists show the card icon in every row, with their texts. Go online and restart: the thumbnails load.
10. **Loading:** set the emulator's network to EDGE and search: grey boxes first, then images. This trigger was not tried when the plan was written.
11. **Look:** dark theme, and 200% font on SCR3, SCR4, SCR6 and SCR7: nothing cut off.

### Emulator results (30.12.2026, Medium Phone API 37)
- **Passed, by the user:** checks 1 to 9 and 11. This covers M2.1, M7.1, T5.3 and C11.1: the thumbnails and the images opened before are still shown after a restart in airplane mode.
- **Gap, check 10 (loading):** not checked. With Wi-Fi off and EDGE on, the emulator had no data connection, so the search showed "No network." The empty grey box while an image loads has not been seen, and no unit test covers it.

## Changed while building
- **Time limits, read in the source code:** Coil uses OkHttp's own, 10 s to connect and 10 s of silence. There is no limit on the total time, so a slow image that keeps arriving is not cut off.
- **Image shape:** the box has the proportions of TCGdex's images (600 x 825), not 63 x 88, so no grey strip shows. The seller's photo box on SCR4 changed with it.
- **Corners:** thumbnails use the 12 dp that DESIGN.md gives for images; the wireframes draw 8 dp.
- `m2_1_search_givesNameAndSet` and `extra_card_givesItsSet` now check only id, name and set, because the image has its own tests.

## Open question
- **The Feed's thumbnail when photos arrive:** does SCR3 keep the official image only, or also show the seller's photo? The user decides in step 5.3. Until then, the `photoUrl` row of SPEC.md stays as it is and still names SCR3.

## Not in this step
Bottom sheet and `BackHandler`, screenshots, seller's photo, profile picture, Firestore.

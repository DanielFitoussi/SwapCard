# SwapCard

SwapCard is a marketplace for buying and selling Pokemon cards. A seller posts a listing with a photo of the card, condition, price in USD and a description. Official card data comes from the TCGdex REST API. Buyers browse a feed and contact the seller outside the app.
This is a solo project, with approval for a solo submission, so the team-of-3 items (map, GPS) do not apply.

## Stack
Kotlin, Jetpack Compose with Material 3, Navigation 3 (pending confirmation: SPEC.md open question 1), ViewModel and StateFlow, Room, Ktor, Metro for DI, Firebase Authentication, Coil for images only. Use only what the course taught. Versions live only in `gradle/libs.versions.toml`.

UI language: English.

## Architecture
MVVM and UDF: one UiState per screen, data through a repository. Details are in `docs/standards.md`.

## Commands (Windows PowerShell)
- Build: `.\gradlew.bat assembleDebug`
- Test: `.\gradlew.bat test`
- Lint: `.\gradlew.bat lint`
- detekt: set up with CI in stage 3 (docs/standards.md TC2).

## Never
- Use Navigation Compose, Material 2, XML layouts, Fragments or AppCompat.
- Hard-code UI strings.
- Put a version anywhere except `libs.versions.toml`.
- Commit `google-services.json`, keystores or API keys.
- Build anything that is not in `SPEC.md`.

## Verify
Verify what you write. Build it and check it. Do not claim it works until you have.

## Done means
It builds, you ran it on the emulator, tests pass, and you listed every file you changed. No PR or CI yet. Add them here when CI exists.

## When unsure
Ask. Do not guess. Check `SPEC.md` first, then `docs/standards.md`.

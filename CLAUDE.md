# SwapCard

SwapCard is a marketplace for buying and selling Pokemon cards. A seller posts a listing with a photo of the card, condition, price in USD and a description. Official card data comes from the TCGdex REST API. Buyers browse a feed and contact the seller outside the app.
This is a solo project, with approval for a solo submission, so the team-of-3 items (map, GPS) do not apply.

## Stack
Kotlin, Jetpack Compose with Material 3, Navigation 3, ViewModel and StateFlow, Ktor, Metro for DI, Firebase Authentication, Coil for images only. Use only what the course taught.
Data lives in Firestore, images in Cloudinary, and Room is the local store; Preferences DataStore keeps only the refresh bookmarks and how far the Feed was loaded (decisions [0001](docs/decisions/0001-firestore-and-cloudinary.md), [0002](docs/decisions/0002-screens-read-from-room.md), [0010](docs/decisions/0010-refresh-from-a-bookmark.md)).

UI language: English.

## Architecture
MVVM and UDF. UI → `domain/` ← `data/`, wired by Metro (decisions [0003](docs/decisions/0003-thin-domain-layer.md), [0008](docs/decisions/0008-metro.md)).

## Read before writing
| Before you write | Read |
|---|---|
| Any code | [docs/standards.md](docs/standards.md), [docs/architecture.md](docs/architecture.md) |
| Navigation | [docs/navigation.md](docs/navigation.md) |
| A feature | [SPEC.md](SPEC.md) |
| A change to an earlier choice | [docs/decisions/](docs/decisions/) |

## Commands (Windows PowerShell)
- Build: `.\gradlew.bat assembleDebug`
- Test: `.\gradlew.bat test`
- Lint: `.\gradlew.bat lint`
- detekt: `.\gradlew.bat detekt detektMain detektTest` (rules: detekt defaults plus config/detekt/detekt.yml; the last two add type resolution).

## Reading and searching
To read or search files, use Read, Grep and Glob, not Bash (cat, grep, find, ls). Bash is for the build, test and git commands. Before each Bash command, check that it does not only read or search files (REVIEW_LOG 78).

## Never
- Use Navigation Compose.
- Put a version anywhere except `gradle/libs.versions.toml`.
- Commit `google-services.json`, keystores or API keys.
- Build anything that is not in `SPEC.md`.

## Done means
It builds, the user ran it on the emulator (the builder lists those checks under Not run), tests pass, and you listed every file you changed. Do not claim it works until you have checked it.
main is protected: every change goes through a pull request, and it merges only when CI is green.

## When unsure
Ask. Do not guess. Check `SPEC.md` first, then `docs/standards.md`.

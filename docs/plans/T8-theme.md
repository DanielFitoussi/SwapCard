# Plan 3.1: app theme (T8.1 to T8.4, T8.7 previews; U1, U2, U7 to U11)

No blocking gap. Open question 2 does not apply: "How are C3.2 (session no longer valid) and M5 (card source unreachable while the phone is online) triggered for a check?" Branch: `feature/theme`. No new dependencies; if one turns out to be needed, I stop and ask.

**Files** (theme files are in `app/src/main/java/com/danielfitoussi/swapcard/ui/theme/`)
- `Color.kt`: replace purple with the exported light and dark values. `shadow` has no `ColorScheme` slot; any other role the library rejects will be reported.
- `Theme.kt`: both schemes, dynamic colour on Android 12+ (on by default), system dark setting, shapes, spacing.
- `Type.kt`: the M3 default `Typography()`, which should match DESIGN.md (tested).
- New `Shape.kt` (4, 8, 12, 16, 28 dp) and `Spacing.kt` (4, 8, 12, 16, 24, 32 dp, CompositionLocal, `MaterialTheme.spacing`).
- New `ThemePreviews.kt`: `@ThemePreviews` with Light, Dark, Font 200%, Small phone (`widthDp = 320`) and Tablet, as in lecture 4 without Hebrew.
- New `ThemeSample.kt`: colours, type and shapes, previewed with dynamic colour off so our scheme shows. **Step 3.2 replaces it.**
- `app/src/main/res/values/strings.xml`: every `ThemeSample` string (U3).
- `MainActivity.kt`: replace "Hello Android" with `ThemeSample`, until step 3.2.
- `app/src/main/AndroidManifest.xml`: `android:supportsRtl="false"`, so the app stays left-to-right on every phone.
- `app/src/main/res/values/colors.xml`: delete (template purple and teal).
- New `app/src/main/res/values-night/themes.xml`: dark launch window, so dark mode does not flash white at startup.

**No Hebrew preview:** the UI is English only.

**Unit tests** (in `app/src/test/`, no new dependency)
- `ColorSchemeTest`: `t8_1_…` compares every light and dark role that `ColorScheme` accepts with `material-theme.json`. It reads `../docs/ux/material-theme.json` as plain text (unit tests run from `app/`), cuts out the exact `"light"` and `"dark"` blocks, and reads the `"role": "#RRGGBB"` pairs with a Kotlin `Regex`. It fails if a block or a role is missing. `org.json` is not used: it is a stub in local unit tests.
- `TypeAndShapeTest`:
  - `extra_typography_…` compares type with DESIGN.md. It is `extra_` because T8.4 is about screens having no hard-coded values, which this test does not check.
  - `extra_shapes_…` and `extra_spacing_…`: no check id covers these values.
- Break one colour, see the test fail, and restore it.
- Gradle does not track the JSON as a test input, so after a change to the JSON alone, run the tests with `--rerun-tasks`.

**Checked by code search**
- T8.4: no hex values, font sizes or custom text styles outside the theme.

**Previews and emulator, not unit tests**
- Previews: all five look right (T8.7, U11).
- Emulator: switch system dark mode (T8.2); change the wallpaper on Android 12+ and check the app follows; run on Android 11 or lower and see our blue (T8.3). If no such emulator exists, report it as not run.

**Order:** colours and tests; type, shapes, spacing; previews, sample, strings, manifest and MainActivity. Then test, build, lint, detekt.

**Docs:** save this plan to `docs/plans/T8-theme.md`, add one `docs/ai-log.md` row. No commit.

**For step 3.2:** replace `ThemeSample`. DESIGN.md gives chips 28 dp, but M3 chips default to 8 dp, so chips will need the shape set where they are used.

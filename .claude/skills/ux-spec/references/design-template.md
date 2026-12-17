# DESIGN.md template

Section order for `docs/ux/DESIGN.md`. Keep the headings as written, so validate mode can find them. This is the only file where hex values are allowed.

## Section order

1. `# <App name>: design`
2. `## Source`
3. `## Seed colour`
4. `## Colour roles`
5. `## Contrast check`
6. `## Type roles`
7. `## Shapes`
8. `## Spacing`
9. `## Dynamic colour`
10. `## How screens use this file`

## 2. Source
Say where the colour values came from, in one of three forms:
- **Material Theme Builder export:** name the export as the user gave it (file name, or "pasted by the user"). The values are copied exactly. Nothing is adjusted.
- **Generated:** name the tool or method that produced the values.
- **Approximation:** say that the values were derived by hand with the M3 tonal method, mark it `[ASSUMPTION: replace with Material Theme Builder output]`, and say that the roles may change when it is replaced.

If part of an export is missing, say which part and how it was derived.

## 3. Seed colour
One seed colour: the hex value, a short name for it, and one sentence on why it fits the app (from the user's answer or from the PRD). If the user gave no colour, say how it was chosen and mark it `[ASSUMPTION]`.

## 4. Colour roles
One table with a light and a dark column. A table is right here, because it is a reference list. Every role below gets a row:

Primary group: `primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`
Secondary group: `secondary`, `onSecondary`, `secondaryContainer`, `onSecondaryContainer`
Tertiary group: `tertiary`, `onTertiary`, `tertiaryContainer`, `onTertiaryContainer`
Error group: `error`, `onError`, `errorContainer`, `onErrorContainer`
Surface group: `background`, `onBackground`, `surface`, `onSurface`, `surfaceVariant`, `onSurfaceVariant`, `surfaceTint`, `surfaceDim`, `surfaceBright`, `surfaceContainerLowest`, `surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh`, `surfaceContainerHighest`
Other: `outline`, `outlineVariant`, `inverseSurface`, `inverseOnSurface`, `inversePrimary`, `scrim`, `shadow`

| Role | Light | Dark | Used for |
|---|---|---|---|

"Used for" is one short phrase per role, in the app's terms (for example, "top app bar background"), so screens can name the role.

## 5. Contrast check
For each pair below, the ratio in light and in dark, and pass or fail against 4.5:1 (text) or 3:1 (large text and icons):
- `onPrimary` on `primary`, `onPrimaryContainer` on `primaryContainer`
- `onSecondary` on `secondary`, `onSecondaryContainer` on `secondaryContainer`
- `onTertiary` on `tertiary`, `onTertiaryContainer` on `tertiaryContainer`
- `onError` on `error`, `onErrorContainer` on `errorContainer`
- `onSurface` on `surface`, `onSurfaceVariant` on `surfaceVariant`, `onBackground` on `background`
- `outline` on `surface` (3:1)

Compute the ratios with the WCAG formula and show the two numbers behind one example. List the failures in one line under the table. Write "no failures" if there are none.

## 6. Type roles
The 15 M3 roles, each with size, line height, weight and one phrase on where it is used:
`displayLarge`, `displayMedium`, `displaySmall`, `headlineLarge`, `headlineMedium`, `headlineSmall`, `titleLarge`, `titleMedium`, `titleSmall`, `bodyLarge`, `bodyMedium`, `bodySmall`, `labelLarge`, `labelMedium`, `labelSmall`.

Use the M3 baseline sizes unless the user asked for something else. The typeface is the platform default. Do not name a font that has to be downloaded. Sizes are `sp`. Screens name the role and never a size.

## 7. Shapes
The M3 shape scale with a corner radius in `dp` for each step: extra small, small, medium, large, extra large. Say which component families use which step (for example, cards use medium).

## 8. Spacing
A spacing scale in `dp` with named steps. Use these names and values unless the user gives other values:

| Step | dp |
|---|---|
| xs | 4 |
| s | 8 |
| m | 12 |
| l | 16 |
| xl | 24 |
| xxl | 32 |

The names are fixed so that they map one to one to the fields of a `Spacing` class read as `MaterialTheme.spacing`. If the user gives other values, keep the six names and change only the dp values, and say so in one line. For each step, say what it is used for (for example: `l` for the screen margin, `s` for the gap between list items, `m` for padding inside a card, `xs` for the gap between a label and its field). Text is never given a fixed height.

## 9. Dynamic colour
One short paragraph: on Android 12 and later the system's wallpaper colours replace this scheme, and this scheme is the fallback. Say that every screen must still be readable in both, because contrast is checked only on this scheme.

## 10. How screens use this file
Three lines:
- Screens refer to colour roles, type roles, shape steps and spacing steps by name.
- A screen never contains a hex value, a font size or a raw dp value for spacing.
- A change to a value is made here only.

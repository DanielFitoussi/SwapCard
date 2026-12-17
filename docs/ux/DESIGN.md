# SwapCard: design

## Source
Colour values come from the Material Theme Builder export `docs/ux/material-theme.json` ("Material Theme Builder export 2026-12-17 05:44:31", type CUSTOM), as the user asked. Every value below is copied exactly as exported; none was adjusted. The export holds both a light and a dark scheme, so nothing was derived. The medium and high contrast schemes in the export are not used here.

## Seed colour
`#2F5BD3`, "card blue". It is the seed the user exported as the primary core colour; the tertiary core colour in the export is `#E8A317`, a gold used for the Open to trade and Active tags.

## Colour roles

| Role | Light | Dark | Used for |
|---|---|---|---|
| `primary` | `#0041BA` | `#B5C4FF` | Buttons, FAB icon, selected switch |
| `onPrimary` | `#FFFFFF` | `#00287C` | Text and icons on primary buttons |
| `primaryContainer` | `#2F5BD3` | `#2F5BD3` | FAB background |
| `onPrimaryContainer` | `#DBE1FF` | `#DBE1FF` | Icon on the FAB |
| `secondary` | `#4F5C8B` | `#B7C5F9` | Secondary accents |
| `onSecondary` | `#FFFFFF` | `#202E59` | Content on secondary |
| `secondaryContainer` | `#BDCAFF` | `#3A4774` | Selected filter chip and selected nav item |
| `onSecondaryContainer` | `#475482` | `#A9B6EA` | Text on selected chip and nav item |
| `tertiary` | `#7F5700` | `#FFC158` | Accent text |
| `onTertiary` | `#FFFFFF` | `#432C00` | Content on tertiary |
| `tertiaryContainer` | `#E8A317` | `#E8A317` | Open to trade and Active tags |
| `onTertiaryContainer` | `#5B3D00` | `#5B3D00` | Text on the Open to trade and Active tags |
| `error` | `#BA1A1A` | `#FFB4AB` | Error text and icons |
| `onError` | `#FFFFFF` | `#690005` | Content on error |
| `errorContainer` | `#FFDAD6` | `#93000A` | Inline error messages |
| `onErrorContainer` | `#93000A` | `#FFDAD6` | Text of inline error messages |
| `background` | `#FAF8FF` | `#11131A` | Screen background |
| `onBackground` | `#1A1B23` | `#E2E1EC` | Text on the screen background |
| `surface` | `#FAF8FF` | `#11131A` | Top app bar, text fields, dialog base |
| `onSurface` | `#1A1B23` | `#E2E1EC` | Primary text |
| `surfaceVariant` | `#E0E1F2` | `#434654` | Image placeholders, switch track |
| `onSurfaceVariant` | `#434654` | `#C4C5D6` | Secondary text, icons, unselected nav items, Sold tag text |
| `surfaceTint` | `#2755CD` | `#B5C4FF` | Elevation tint |
| `surfaceDim` | `#D9D9E3` | `#11131A` | Page behind the wireframes |
| `surfaceBright` | `#FAF8FF` | `#373941` | Brightest surface in dark |
| `surfaceContainerLowest` | `#FFFFFF` | `#0C0E15` | Lowest container |
| `surfaceContainerLow` | `#F3F3FD` | `#1A1B23` | Listing cards |
| `surfaceContainer` | `#EDEDF7` | `#1E1F27` | Navigation bar |
| `surfaceContainerHigh` | `#E8E7F2` | `#282A31` | Dialog background |
| `surfaceContainerHighest` | `#E2E1EC` | `#33343C` | Sold tag background, switch track |
| `outline` | `#747685` | `#8E909F` | Text field borders, outlined buttons |
| `outlineVariant` | `#C4C5D6` | `#434654` | Dividers, card borders |
| `inverseSurface` | `#2F3038` | `#E2E1EC` | Snackbar background, phone frame |
| `inverseOnSurface` | `#F0F0FA` | `#2F3038` | Snackbar text |
| `inversePrimary` | `#B5C4FF` | `#2755CD` | Action text on the snackbar |
| `scrim` | `#000000` | `#000000` | Dialog scrim |
| `shadow` | `#000000` | `#000000` | Elevation shadow |

## Contrast check
WCAG 2.x ratio = (L1 + 0.05) / (L2 + 0.05), with L the relative luminance. Thresholds: 4.5 for text pairs, 3.0 for `outline` on `surface`.

| On-colour on colour | Light | Dark | Needed |
|---|---|---|---|
| `onPrimary` on `primary` | 8.52:1 pass | 7.72:1 pass | 4.5:1 |
| `onPrimaryContainer` on `primaryContainer` | 4.56:1 pass | 4.56:1 pass | 4.5:1 |
| `onSecondary` on `secondary` | 6.49:1 pass | 7.75:1 pass | 4.5:1 |
| `onSecondaryContainer` on `secondaryContainer` | 4.57:1 pass | 4.53:1 pass | 4.5:1 |
| `onTertiary` on `tertiary` | 6.43:1 pass | 8.14:1 pass | 4.5:1 |
| `onTertiaryContainer` on `tertiaryContainer` | 4.58:1 pass | 4.58:1 pass | 4.5:1 |
| `onError` on `error` | 6.46:1 pass | 7.72:1 pass | 4.5:1 |
| `onErrorContainer` on `errorContainer` | 7.24:1 pass | 7.24:1 pass | 4.5:1 |
| `onSurface` on `surface` | 16.27:1 pass | 14.33:1 pass | 4.5:1 |
| `onSurfaceVariant` on `surfaceVariant` | 7.23:1 pass | 5.49:1 pass | 4.5:1 |
| `onBackground` on `background` | 16.27:1 pass | 14.33:1 pass | 4.5:1 |
| `onSurfaceVariant` on `surfaceContainerHighest` | 7.23:1 pass | 7.25:1 pass | 4.5:1 |
| `outline` on `surface` | 4.27:1 pass | 5.87:1 pass | 3.0:1 |

Example: light `onPrimary` `#FFFFFF` has luminance 1.0000 and `primary` `#0041BA` has luminance 0.0733, so the ratio is (1.0000 + 0.05) / (0.0733 + 0.05) = 8.52:1.

Failures: no failures. Values are not adjusted, because the export must stay exact.

## Type roles
Platform default typeface; no font is downloaded. Sizes follow the M3 baseline.

| Role | Size (sp) | Line height (sp) | Weight | Used for |
|---|---|---|---|---|
| `displayLarge` | 57 | 64 | 400 | Not used in v1 |
| `displayMedium` | 45 | 52 | 400 | Not used in v1 |
| `displaySmall` | 36 | 44 | 400 | Not used in v1 |
| `headlineLarge` | 32 | 40 | 400 | Not used in v1 |
| `headlineMedium` | 28 | 36 | 400 | Not used in v1 |
| `headlineSmall` | 24 | 32 | 400 | Empty and error screen titles |
| `titleLarge` | 22 | 28 | 400 | Top app bar titles, dialog titles |
| `titleMedium` | 16 | 24 | 500 | Card name on a listing row, section titles |
| `titleSmall` | 14 | 20 | 500 | Small headings |
| `bodyLarge` | 16 | 24 | 400 | Field text, radio labels, switch labels |
| `bodyMedium` | 14 | 20 | 400 | Listing details, messages |
| `bodySmall` | 12 | 16 | 400 | Field labels |
| `labelLarge` | 14 | 20 | 500 | Button text |
| `labelMedium` | 12 | 16 | 500 | Tags |
| `labelSmall` | 11 | 16 | 500 | Not used in v1 |

## Shapes
| Step | Corner radius | Used for |
|---|---|---|
| extra small | 4dp | Text fields, snackbars |
| small | 8dp | Tags, inline messages |
| medium | 12dp | Cards, images |
| large | 16dp | FAB, nav item indicator |
| extra large | 28dp | Buttons, chips, dialogs |

## Spacing
The six fixed step names with the default values; no custom values were given.

| Step | dp | Used for |
|---|---|---|
| xs | 4 | Gap between a label and its field, between chips in the switcher |
| s | 8 | Gap between list items and between chips |
| m | 12 | Padding inside a card, gap between form elements |
| l | 16 | Screen margin |
| xl | 24 | Padding of dialogs and centred messages |
| xxl | 32 | Gap between large groups |

Text is never given a fixed height.

## Dynamic colour
On Android 12 and later the system's wallpaper colours replace this scheme, and this scheme is the fallback. Every screen must still be readable with both, because contrast is checked only on this scheme.

## How screens use this file
- Screens refer to colour roles, type roles, shape steps and spacing steps by name.
- A screen never contains a hex value, a font size or a raw dp value for spacing.
- A change to a value is made here only.

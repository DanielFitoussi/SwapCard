# UX rubric

Validate mode scores every criterion 0, 1 or 2 and quotes the line from the file that justifies the score. A score with no quote is not valid. Total: 20 criteria, maximum 40.

Scale for every criterion:
- **2** fully met, and the quote shows it.
- **1** partly met: some screens or ids do, others do not. Name which ones fail.
- **0** not met, or the file that should hold the evidence is missing. Quote what is missing, for example the heading that is absent.

## A. Traceability (5 criteria, 10 points)

1. **Must requirements with a UI have a screen.** Every Must id that a user can see or do on a specific screen appears under at least one screen. A Must with no UI is listed as `no screen: <reason>` and a cross-cutting one as `all screens: <where it is defined>`. Neither is counted as missing. A missing reason or a missing place of definition counts as a missing screen. A no-UI Must placed on a screen is a forced mapping and counts as an error of the same weight as a missing screen. Evidence: the map line carrying the id, or the `no screen` or `all screens` line. Score 1 if one or two errors, 0 if more.
2. **Must requirements with a UI have a use case.** Every Must id that a user can see or do on a specific screen appears in at least one use case. A no-UI or cross-cutting Must needs none, and a use case built only to carry one is a forced mapping. Same scoring as 1.
3. **Every screen serves a requirement.** Each screen lists at least one existing requirement id. A screen with none scores the whole criterion 0 and is named in the fixes. A screen whose only requirements are ones with no UI counts as a screen with none.
4. **Ids are real.** Every requirement id used in the three files exists in SPEC.md or the PRD, written the same way. An invented or renamed id scores 0.
5. **Ids are unique.** No screen id and no use case id appears twice, and new use case ids come after the highest existing one. A reused id with a different meaning scores 0.

## B. EXPERIENCE.md (8 criteria, 16 points)

6. **Screen map.** Lists every screen with entry points and navigation. Evidence: the map section.
7. **Use cases have alternative flows.** Each use case has a main flow and at least one alternative flow in numbered steps that name screens and states. Score 1 if some use cases have only a main flow.
8. **State tables are complete.** Every screen has a table with content, loading, empty, error, offline, and permission denied where the screen asks for a permission, plus any state the PRD or SPEC.md implies. Score 1 if a state is missing on some screens. Score 0 if any screen has only a Content state.
9. **UI text is exact.** Each state row holds the literal string in the UI language from CLAUDE.md, not a description such as "shows an error". Score 1 if some rows describe instead of quoting.
10. **Failure paths are covered.** Each "Fail" line in the Must requirements has a state row whose text matches it. Quote the requirement and the row.
11. **M3 components are named.** Each screen lists M3 components by their real names and says what each is for. Score 0 if a component from Material 2 or a View-based toolkit appears.
12. **Accessibility floor is stated and applied.** The four rules (48dp targets, content descriptions, 200% font, contrast) are stated, and each screen has notes where it needs more than the default, for example an image or an icon button.
13. **No hex values.** EXPERIENCE.md refers to colour roles only. Any hex value scores 0.

## C. DESIGN.md (4 criteria, 8 points)

14. **One seed colour, with its source.** A single seed colour is given. If a Material Theme Builder export was used, it is named as the source and its values are unchanged. If not, the method is named, and an approximation is marked `[ASSUMPTION]`.
15. **Colour roles for light and dark.** Every M3 role in `references/design-template.md` has a light and a dark value. Score 1 if some roles are missing, 0 if a whole scheme is missing.
16. **Contrast is checked.** The ratios of on-colours against their containers are reported for both schemes, and failures are listed. Score 0 if no ratio is given.
17. **Type, shapes and spacing.** The type roles, shape sizes and spacing scale are given. Screens refer to roles and never to raw sizes or hex values.

## D. wireframes.html (3 criteria, 6 points)

18. **One phone per screen, with ids above it.** Every screen in the map has a phone with its id and requirement ids above it. Score 1 if a screen is missing.
19. **State switcher and theme toggle.** Every phone has a switcher with one button per state row, and one toggle switches all phones between light and dark. Score 1 if some phones lack a switcher.
20. **Self-contained, and taps follow the use cases.** No network URL outside comments, no external font, image or script. Every tap target names a screen and state from a use case step. Quote one `data-go` and the step it comes from. Any network asset scores 0.

## Consistency checks (do not score, report if they fail)
- The text of a state in EXPERIENCE.md equals the text in wireframes.html. Quote both when they differ.
- The language of the UI text equals the `UI language:` line in CLAUDE.md.

## Reading the total
- 36 to 40: ready to use.
- 28 to 35: usable, fix the top 3 first.
- Below 28: rework before building screens from it.

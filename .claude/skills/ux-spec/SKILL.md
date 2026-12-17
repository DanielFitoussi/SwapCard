---
name: ux-spec
description: Turns docs/PRD.md and SPEC.md into the three UX files of an app project, docs/ux/EXPERIENCE.md (screen map, use cases, state tables with exact UI text, M3 components, accessibility floor), docs/ux/DESIGN.md (seed colour, M3 colour roles for light and dark, type, shapes, spacing) and docs/ux/wireframes.html (one phone per screen with state switcher and light/dark toggle). Use whenever the user wants to design the screens, make a UX spec, a screen map, wireframes, a design system or a colour scheme from the requirements, or says "what screens does my app need", even if they never say "UX". Also use for "validate", "score" or "check" the UX files (validate mode, read-only). Not for the PRD, SPEC.md, architecture or Compose code.
---

# ux-spec

Builds three files from the requirements, so that every screen exists because a requirement needs it and every requirement shows up on a screen. The checks run both ways, because a screen nobody asked for and a requirement nobody designed are both defects.

Two modes. Pick by what the user asked:

- **Write mode** (default): read, interview, propose the screen map, wait, then write the files.
- **Validate mode**: the user asks to validate, score, check or review the UX files. Read-only. Go to "Validate mode".

Bundled files, read them when the step says so:

- `references/experience-template.md`: section order of EXPERIENCE.md and the state-table columns.
- `references/design-template.md`: the sections of DESIGN.md and the full list of M3 roles.
- `references/ux-rubric.md`: the scoring rubric. Read it in validate mode, and skim it before finishing a draft.
- `assets/wireframes-template.html`: the skeleton you fill in for wireframes.html.

## Write mode

### 1. Check the inputs
If `docs/PRD.md` is missing, say so in one line and stop. Do not guess requirements, do not create a PRD, do not write any file.

Then read `docs/PRD.md`, `SPEC.md` and `CLAUDE.md`. If `SPEC.md` is missing, say so, continue with the PRD ids, and note it in the handover. If `docs/ux/` already has any of the three files, tell the user and ask whether to replace or revise them, because they may hold edits you cannot see.

### 2. Take what the repo already says
- **UI language:** the line `UI language: ...` in CLAUDE.md. If it is missing, ask for it. That counts as one of your 3 questions. All UI text is written in this language.
- **Requirement ids:** exactly as written in SPEC.md (and the PRD where SPEC.md does not carry them), with their priority (Must, Should, Future).
- **Which requirements have a UI.** A requirement has a UI if a user can see or do it on the phone. A requirement about code structure, build, CI, git, tests or process has none. Sort every requirement into one of three groups now:
  - **On a screen:** a user can see or do it on one or more specific screens. A requirement whose acceptance check the user sees on the phone (a state, a message, cached or paged content) goes on the screen where it shows, even if it is about storage, paging or network.
  - **No screen:** only for checks done by code review, build, tests or process. Never force it onto a screen. Write it down as `no screen: <reason>` with a one-phrase reason (for example `no screen: checked by code review`).
  - **Cross-cutting:** only for the theme and app-wide rules. A user can see it, but it applies to every screen and is defined in one place. Write it down as `all screens: <where it is defined>` (for example `all screens: DESIGN.md colour roles and the wireframes theme toggle`). It is not a gap and not a forced mapping, and it is not repeated under each screen.
  If you cannot tell which group, read its acceptance check. If the user sees a result on the phone, it goes on the screen where it shows. If it is still unclear, put it in no screen, mark it `borderline`, and say so in step 4.
- **Use case ids:** the ids already used in the PRD and SPEC.md (for example `UC1`). Reuse them.
- **Constraints:** any rule in CLAUDE.md or `docs/standards.md` about UI, strings, theming, permissions or states. These bind the files you write.

### 3. Ask at most 3 questions
Ask only what the user alone can answer and the repo does not: taste (mood, seed colour, density), a navigation preference, a trade-off. An open question in SPEC.md or the PRD that changes a screen is one of these: ask it, do not settle it with an [ASSUMPTION]. If there are more than three, ask the three that change the most screens, and list the others under the map with the assumption you would use, so the user can answer or accept them. Number them and ask together. Look up everything else. Fewer is better. If an answer leaves a gap, do not ask a fourth question: make the choice, label it `[ASSUMPTION: ...]` where it appears.

### 4. Propose the screen map, then wait
Show the map in chat, before any file exists. For each screen: its id, its name, the requirement ids it serves, the use cases it takes part in, and how the user reaches it. Add the navigation structure in one or two lines.

Then show four short lists:
- **Must requirements with a UI and no screen**: none is allowed, so fix the map until this list is empty or say why it cannot be.
- **Must requirements with no UI or cross-cutting**: every Must id in SPEC.md, the technical ones (for example T2.1) included, is either on a screen in the map or here, as `no screen: <reason>` or `all screens: <where it is defined>`. Borderline ones are marked.
- **Candidate screens with no requirement**: report them here, do not add them to the map.
- **Use cases**: existing ids kept, and any new ones with their number.

End by asking for approval, and stop. Write nothing until the user approves. If they change the map, show the changed map and wait again.

### 5. Ids
- **Screens:** `SCR1`, `SCR2` and so on. Before using the prefix, check that no id in PRD.md, SPEC.md or CLAUDE.md starts with it. If one does, pick another short prefix and say which.
- **Use cases:** reuse the existing id for an existing use case. A new use case is numbered after the highest existing number. Never create a second id that is already taken, and never renumber an existing one. Validate mode reports duplicates.
- **Requirements:** never invent or rename one. If something needs a requirement that does not exist, report it as a gap.

### 6. Write `docs/ux/EXPERIENCE.md`
Read `references/experience-template.md` first. Contents:
- **Screen map:** every screen with its id, the requirement ids it serves, the use cases it takes part in, and its entry points.
- **Use cases:** each use case with a main flow and at least one alternative flow written as numbered steps that name screens and states. Reused ids keep the PRD title. New ones are marked `(new)`.
- **Per screen:** a state table, the M3 components, and the accessibility notes that are specific to that screen.
- **State table:** one row for every state the screen can be in: content, loading, empty, error, offline, permission denied (when the screen asks for a permission), and any state the PRD or SPEC.md implies (for example a deleted item, a failed save, a blocked action). Columns: state, when it appears, exact UI text, component, how the user leaves it. The UI text is the literal string, in the UI language, not a description of it. Never give a screen only a Content state: if a screen truly has no other state, write one row for each state and say "cannot occur: reason". A screen that only displays static data still has to say why nothing else can happen.
- **M3 components:** named as in `androidx.compose.material3` (for example top app bar, navigation bar, card, FAB, dialog, bottom sheet, snackbar, text field, button). Say what each is for.
- **Accessibility floor:** the same four rules for all screens, stated once at the top and checked per screen: touch targets at least 48dp, a content description on every image and icon button, text that stays usable at 200% font size without clipped or overlapping text, and contrast of at least 4.5:1 for body text and 3:1 for large text and icons in both light and dark.

### 7. Write `docs/ux/DESIGN.md`
Read `references/design-template.md` first. Contents: one seed colour, the M3 colour roles for light and dark, the type roles, the shapes and the spacing scale.
- Hex values live only in this file. EXPERIENCE.md and wireframes.html refer to roles (`primary`, `onSurface`) and never to hex values, except that wireframes.html receives the same values as CSS variables named after roles.
- If the user gives a Material Theme Builder export, use its values exactly, without adjusting any of them, and name it as the source in DESIGN.md (file name or what the user said it is). If part of the export is missing (for example no dark scheme), say which part, and derive only that part as below.
- Otherwise derive the roles from the seed with the M3 tonal method. Say which tool or method gave the values. If you could not run a generator, say that the values are an approximation to be replaced by Material Theme Builder output, and mark it `[ASSUMPTION]`.
- Check the contrast of each on-colour against its container in light and dark and report the ratios that fail.
- Dynamic colour: say in one line that on Android 12 and later the system colours replace this scheme, and this scheme is the fallback.
- Do not invent fonts. Use the platform default and name the M3 type roles (`displayLarge` through `labelSmall`) with the sizes of the M3 baseline.

### 8. Write `docs/ux/wireframes.html`
Copy `assets/wireframes-template.html` and fill it in. Rules:
- **One self-contained file.** No fonts, images, scripts or stylesheets from the network. No `http://` or `https://` URL anywhere except in a comment. Inline CSS and inline JavaScript only. Use system font stacks. Draw placeholders with CSS or inline SVG.
- **One phone per screen**, in the screen map order. Above each phone: the screen id, name and requirement ids.
- **A state switcher on every phone**, with one button per row of that screen's state table, in table order. Switching shows exactly the text from EXPERIENCE.md for that state. Write the buttons into the HTML, as the template does. Do not build them with JavaScript.
- **A row marked `cannot occur: <reason>` still gets a `.state` block and a switcher button**, so the buttons equal the table rows. The block shows only that same `cannot occur: <reason>` text, copied from the row.
- **A light/dark toggle** at the top of the page that switches every phone at once. Colours come from CSS variables named after the M3 roles, defined in `:root` for light and `[data-theme="dark"]` for dark.
- **The app bar and the nav bar stay on every state.** Only the content area switches. A state that hides one sets `data-hides` on the state, and its row in EXPERIENCE.md says so.
- **Taps follow the use cases.** Every tappable element has a `data-go` target naming a screen and a state, taken from a use case step. A tap switches to that screen and scrolls it into view, and the use case id is shown in a small label. Elements that no use case reaches are not tappable: they are not a `<button>`, and they are not styled like one.
- Targets at least 48dp (48px in the wireframe), `aria-label` on icon buttons, text that wraps at 200% zoom.
- The file must work when opened from disk.

### 9. Check traceability both ways, then hand over
Build the table: each requirement id, its priority, the screens that serve it, the use cases that carry it. A requirement with no UI has `no screen: <reason>` in the screens column and `none` in the use cases column. A cross-cutting one has `all screens: <where it is defined>` and `none`. Check:
1. Every Must requirement a user can see or do on a specific screen has at least one screen and at least one use case. A Must with no UI or a cross-cutting one is exempt from both, and needs its reason or its place of definition. A no-UI requirement that appears on a screen is a forced mapping: remove it from the screen and report it.
2. Every screen serves at least one requirement. A screen that does not is reported, not added and not hidden.
3. Every id used in the three files exists, and no use case or screen id appears twice.
4. Every screen has more than a Content state.
5. The text of each state is identical in EXPERIENCE.md and wireframes.html.
Fix what you can inside the approved map. Report what you cannot.

Hand over with: the three paths, the number of `[ASSUMPTION]` tags, the traceability result, anything reported and not added, and the one or two choices most likely to be questioned. Do not claim the design is good. Offer validate mode.

## Validate mode
It gives an independent read and changes **no file**: do not write, edit, create or delete anything, not even a typo. Report it instead.

1. If `docs/PRD.md` is missing, say so and stop. If any of the three UX files is missing, say which, score it 0 throughout and continue with the others.
2. Read the PRD, SPEC.md, CLAUDE.md, the three UX files and `references/ux-rubric.md`.
3. Score each rubric criterion 0, 1 or 2, quoting the line from the file that justifies the score. A score with no quote cannot be checked. A quote must be copied from the files under review, the PRD, SPEC.md or CLAUDE.md, never from your own suggested fix.
4. A requirement with no UI is listed as `no screen: <reason>` and a cross-cutting one as `all screens: <where it is defined>`. Neither is a gap. A no-UI requirement placed on a screen is a forced mapping and is scored as wrong. Report exactly four things, in this order:
   - **Verdict:** two sentences at most, with the total score.
   - **Top 3 fixes:** the three highest-value changes, in order, each naming the file and the id. Say the fix, do not apply it.
   - **Rubric table:** criterion, score, quoted evidence.
   - **Traceability table:** requirement id, priority, screens, use cases (`no screen: <reason>` or `all screens: <where it is defined>` where that applies), a mark for each gap and for each forced mapping, plus any screen without a requirement.
5. Offer to switch to write mode if the user wants the fixes applied.

## What the skill never does
- Never writes before the screen map is approved.
- Never adds a screen that no requirement asks for.
- Never forces a requirement with no UI onto a screen.
- Never invents a requirement id, and never takes a requirement id as new.
- Never puts a hex value in EXPERIENCE.md or a screen.
- Never loads anything from the network in the wireframes.
- Never names an app, a brand or a domain in its own files: it learns those from the repo on each run.

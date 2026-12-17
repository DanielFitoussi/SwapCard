# EXPERIENCE.md template

Section order for `docs/ux/EXPERIENCE.md`. Keep the headings as written, so validate mode can find them. Text in angle brackets is filled in from the repo. Never copy the placeholder names into the output.

## Section order

1. `# <App name>: experience`
2. `## Sources`
3. `## Accessibility floor`
4. `## Screen map`
5. `## Use cases`
6. `## Screens`
7. `## Traceability`
8. `## Reported, not added`

## 1. Title and 2. Sources
One line each: the files this was built from (PRD, SPEC.md, CLAUDE.md), the UI language and the line it was read from, and the date. List the `[ASSUMPTION]` tags in one line, with their count.

## 3. Accessibility floor
State these four rules once. Each screen section then adds only what is specific to it.
- Touch targets are at least 48dp in both directions.
- Every image and every icon-only button has a content description. Decorative images say they are decorative.
- At 200% font size no text is clipped or overlaps, and nothing needed to act is pushed off screen. Lists scroll and rows grow.
- Contrast is at least 4.5:1 for body text and 3:1 for large text and icons, in light and dark. The ratios are in DESIGN.md.

## 4. Screen map
A table is allowed here, because it is a reference list. Columns:

| Screen | Name | Serves (requirement ids) | Use cases | Reached from |
|---|---|---|---|---|

Under it, two or three lines on the navigation structure: the top-level destinations, how the user moves between them, and what back does. Ids are written as they appear in SPEC.md. Screen ids are `<prefix><n>`, chosen as SKILL.md step 5 says.

## 5. Use cases
One block per use case, in id order.

```
### <UC id>. <title>   [existing | (new)]
Actor: <who>
Serves: <requirement ids>
Starts on: <screen id>
Precondition: <for example: signed in, online | signed out | none>

Main flow
1. <User action> on <screen id> in state <state>.
2. <System response>, now <screen id> in state <state>.
...

Alternative flow A: <what differs>, from step <n>
1. ...
Ends: back at step <n> | on <screen id>
```

Rules:
- A reused id keeps the title and meaning it has in the PRD or SPEC.md. Only the flows are added.
- A new id is `(new)` and numbered after the highest existing one.
- Every step names a screen and a state that exist in section 6.
- The precondition names the account state and the network state the use case starts in, or says `none`. An alternative flow that changes a precondition (for example, the network drops) says so in its first step.
- Every Must requirement the use case serves has an alternative flow for its failure path (no network, invalid input, not allowed, source unreachable), unless the requirement has none.
- The steps are the source for the taps in wireframes.html.

## 6. Screens
One block per screen, in map order.

```
### <screen id>. <name>
Serves: <requirement ids>
Use cases: <UC ids>
Purpose: <one sentence>

Components
- <M3 component>: <what it is for here>

States
| State | When it appears | UI text | Component | Leaves by |
|---|---|---|---|---|
| Content | ... | "..." | ... | ... |
| Loading | ... | "..." | ... | ... |
| Empty | ... | "..." | ... | ... |
| Error | ... | "..." | ... | ... |
| Offline | ... | "..." | ... | ... |
| Permission denied | ... | "..." | ... | ... |
| <implied state> | ... | "..." | ... | ... |

Accessibility notes
- <only what goes beyond the floor>
```

Rules for the state table:
- The "UI text" column holds the literal string in the UI language, in quotation marks. For a state with several strings (title, body, button) list each, labelled.
- Include a row for every state in the list above that can happen on this screen. A state that cannot happen gets a row that says `cannot occur: <reason>`. Never delete the row.
- A screen with only a Content row is incomplete. Look for the states the PRD or SPEC.md imply: a failed save, a blocked action, an item deleted meanwhile, an invalid input, a session that has ended.
- "Permission denied" appears only when the screen asks for a permission. Say which permission, why the app needs it, and what works without it.
- Counts in text use plural forms, written out for each form.
- If a state hides the app bar or the nav bar, write `hides: app bar` or `hides: nav bar` in its Component cell. Otherwise both stay.
- Text is written once here. wireframes.html copies it exactly.
- Colours are roles (`primary`, `onSurface`), never hex values.

## 7. Traceability
Two tables, both as reference lists.

| Requirement | Priority | Screens | Use cases |
|---|---|---|---|

| Screen | Requirements it serves |
|---|---|

A requirement with no UI shows `no screen: <reason>` in the Screens column and `none` in the Use cases column. A cross-cutting requirement shows `all screens: <where it is defined>` and `none`. Neither is a gap.

Under them, one line each: the Must requirements with a UI and no screen, the Must requirements with a UI and no use case, the screens with no requirement. Write "none" when empty. Never leave the lines out.

## 8. Reported, not added
Candidate screens or flows that no requirement asks for, each with the reason it came up and the requirement that would justify it. If there are none, write "none". Nothing in this section appears in the map, the tables or the wireframes.

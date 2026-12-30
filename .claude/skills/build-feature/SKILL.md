---
name: build-feature
description: SwapCard's procedure for building a feature from the docs. It reads CLAUDE.md and the spec, checks the spec for gaps, plans files and tests, builds in small steps, runs the tests, updates the docs and ends with a hand-off report that separates what was run from what was not. Use whenever the user asks to build, implement, add, code, continue or "do" a feature, screen, ViewModel, repository or SPEC item (for example "build C1", "do the feed", "add a screen for X", "implement Profile"), even if they name no file and never say "feature". Also use when the request may ask for something the spec does not contain, because the first job is to find that out. Not for writing or changing the PRD, SPEC.md, the UX files or the navigation graph, and not for code review or CI.
---

# build-feature

Builds one feature from the docs, so that the code matches what the spec says and the report says only what was seen. Two things go wrong when an agent builds from a vague request: it fills a spec gap with a guess, and it reports "done" for checks it never ran. The steps below stop both.

The rules for code, UI, tests and navigation live in `CLAUDE.md`, `docs/standards.md` and `docs/navigation.md`. This skill points to them and does not repeat them. When the task touches navigation code, also use the `navigation3` skill.

## 1. Read

Read, in this order:
1. `CLAUDE.md`: the stack, the commands, Never, Done means.
2. `SPEC.md`: the feature's section and every check id in it, "Out of scope", "Done means (for a feature)" and "Open questions".
3. `docs/PRD.md`: the requirements behind those ids. If it disagrees with SPEC.md, the PRD wins (SPEC.md says so).
4. `docs/ux/EXPERIENCE.md`: the screens, their state tables and the exact UI text. `docs/ux/DESIGN.md` only if the feature touches the theme.
5. `docs/navigation.md`: the keys and the moves for these screens.
6. `docs/standards.md`: cite rules by id in the plan.

Name the feature by its SPEC ids (for example C1.1 to C1.3). If the request maps to no id, that is a gap (step 2).

## 2. Look for a gap, and stop on one

A gap is any of these:
- The request names a screen, field or behaviour that has no id in SPEC.md, no screen in `docs/ux/EXPERIENCE.md` or no key in `docs/navigation.md`. Items under "Out of scope", including F1 to F5, are not in the spec.
- Two spec files disagree about it. Say which lines.
- An open question in SPEC.md that the feature depends on has no answer. Match each open question to the feature by its check ids. When you decide that an open question does not block the feature, copy its sentence word for word inside quotation marks, then name the check ids it covers that the feature does not use. A paraphrase is not a quote.
- A check has no trigger, state or exact text to build against.

When there is a gap, **stop before any plan, code or doc edit**, and reply in this shape:
- **Gap:** one sentence.
- **Evidence:** the file and the id or line, quoted, and the files you checked that do not have it.
- **Not blocked:** the part of the request the spec does cover, if any.
- **Options:** two or three, one line each, with the one you recommend.
- Then ask which one, and wait.

Do not choose for the user, do not label a guess `[ASSUMPTION]` to get past it, and do not edit the spec files to make the request fit. Those files hold the user's decisions, and a guess here becomes code that is expensive to undo. A gap that shows up in the middle of a build gets the same treatment: finish the current slice, stop, and report it with the build state.

## 3. Plan, then wait

Plan first, as llms.txt point 9 requires. In the main session, write the plan in plan mode; if the session is not in plan mode, ask the user to switch to it. In a subagent, write the plan in your reply and stop. The plan has:
- The feature and every check id it covers.
- **Files:** each path, new or changed, one line on why, its layer (`docs/architecture.md`, "Layers") and the ids of the rules it touches, or "none", for example `domain/MarkAsSoldUseCase.kt`, domain, A4 and A7. Follow the package rules in `docs/standards.md` (A7).
- **Tests:** each test file and the check ids it covers. Every ViewModel has tests (TC1). A check that needs a human, an emulator or a second phone is not a unit test; list it separately with how it will be checked. Start each test name with the check id it covers (for example c1_2_shortPassword_isInvalid). A test for a state that has no check id starts with extra_, and the plan says why it is needed.
- **Slices:** the build order, each slice small enough to compile on its own (for example data, then ViewModel and UiState, then screen, then navigation).
- **detekt:** check every new or changed file against detekt's limits before it is written, all of them and not only the last one that failed: functions in a file with its helpers and previews, parameters, complexity, the file name against its declarations, magic numbers, a `suspend` that is not needed. Test classes too: before adding tests to one, count its size against LargeClass, and if it would pass the limit, plan a new test file (REVIEW_LOG 58, 59, 68, 69, 82).
- **Running work:** for each call that can outlast its screen or its user, what happens to it when the screen closes, the user changes or the same action starts again. Work that must finish is done before the state change that closes the screen, and an old job is cancelled before a new one takes its place (REVIEW_LOG 62, 64, 71, 74).
- **Triggers:** a command or trigger that a check depends on (for example an adb command that makes a failure happen) is tried before the plan builds a rule on it (REVIEW_LOG 84).
- **Docs:** which docs change in step 6.

Ask the user to review it and wait. If the plan asks the user questions, an approval that does not answer them is not an answer: ask them again before you build, and never use your own recommendation as the answer. After the user approves or corrects it, save the corrected plan to `docs/plans/<ids>-<short-name>.md`, because SPEC.md "Done means" asks for it there. The saved plan is the whole plan: every file, test and slice, with the user's corrections. Never save a pointer to the hand-off instead.

## 4. Build in small steps

Build only on a feature branch, as llms.txt point 9 requires. If git branch --show-current prints main, stop and ask the user to create one; do not create or switch branches yourself.

For each slice: write the code and its tests together, then run `.\gradlew.bat test`, `.\gradlew.bat assembleDebug` and `.\gradlew.bat detekt detektMain detektTest`, and fix what breaks before the next slice (REVIEW_LOG 37, 48). Read the screen's state table in `docs/ux/EXPERIENCE.md` and use its text exactly.

For a slice that adds or replaces a screen, follow the `new-screen` skill; its steps 2 to 7 go in the step 3 plan.

Stay inside the plan. If a file not in the plan is needed, add it to the plan and list it in the hand-off. A file in a different folder or under a different name than the plan is a plan change too: list it in the hand-off. If a new dependency is needed, it is a plan change: stop and ask.

Once the logic is in, meet TC3 in `docs/standards.md`: break the logic, run the tests, see them fail, restore it, run again. Make one break per round: run, restore and `cmp` before the next break. If two breaks must share a round, the hand-off says which test-to-break matches were seen and which were only read from the code (REVIEW_LOG 77, 81). Any test you did not see fail goes under "Not run".

Before the first break, copy each file you will break to the scratchpad. Undo each break with Edit, with the old text copied from the file and not from memory; never copy a file back with `cp`. After each restore compare each with `cmp`: the restore is finished only when every file is equal. Put the result in the hand-off (REVIEW_LOG 44, 57, 67).

To test an in-between state (a dialog while an action runs, a listing while its delete finishes), hold the action there with a gate in the fake, then check what is shown (REVIEW_LOG 47).

A ViewModel test counts for TC3 only when a break in the ViewModel itself makes it fail; a break in a use case is not enough (REVIEW_LOG 49).

Every branch that turns a result into a state, and the Loading state while Retry waits, needs a test that fails when that branch is changed, and a fake records the arguments it is given so the tests can check them. A test that something is refused comes with a test that the right input is accepted, through the whole path (for example sign up, log out, then log in to the same account) (REVIEW_LOG 49, 52, 73).

A file that exists only on the user's machine and is kept out of git (for example `google-services.json`) is a blocker to report. Never create or fake it.

## 5. Verify

Run, with the commands from CLAUDE.md: `.\gradlew.bat test`, `.\gradlew.bat assembleDebug`, `.\gradlew.bat lint` and `.\gradlew.bat detekt detektMain detektTest`. CI runs the same four on every push and pull request (CLAUDE.md, Done means). Read the output. A failure is fixed or reported with its first error line, never summarized as "mostly passing".

You do not run an emulator. List every emulator check under Not run, by id, so the user can run it.

## 6. Update the docs

The docs describe what the spec decided, so code follows them and not the other way round. Never edit a doc to match code you wrote, because that hides a gap. What you update:
- `SPEC.md`: the status word of the feature (the "not started" in its heading), and only to what the hand-off supports. Do not reword a check.
- `docs/navigation.md`, `docs/ux/*`, `docs/PRD.md`: only a fact the build settled that the doc says is open, and say so in the hand-off. If the build needs the doc to say something different, that is a gap: stop.
- `docs/ai-log.md`: one new row with the same columns as the rows above it, the date in the same format, the user's main prompt quoted exactly or marked as a summary, and the files built in the Result column. Leave the commit hash out: nothing is committed yet. If the user did not give the step or session name, write `(to fill)` there and say so in the hand-off.
- `REVIEW_LOG.md` is the user's. Do not edit it. Put what you got wrong and corrected in the hand-off, so the user can log it.

## 7. End with the hand-off report

Never commit, push, merge or open a pull request. End with the report in `references/handoff-template.md`: read it now and fill in every section, in its order. "Files to add" lists every path again, one per line, even when it repeats "Changed files". Never write "see above" or "the files above": the user copies this list into git add. Your final message is the whole report, every section, not a shorter version of the saved one.

Write "Not run" before you say anything is finished. A check is passing only if it sits under "Ran". Do not write "works" or "done" for anything under "Not run", and do not add a closing sentence that claims more than the Ran list shows.

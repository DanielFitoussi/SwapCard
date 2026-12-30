# Review log

Things the agent got wrong, and how they were fixed. One entry per real finding, with five fields: Generated, Why wrong, Found by, Fix, Rule (lecture 1, slide 33).

## 1 · A summary dropped words that change the meaning (step 0.8)
- Generated: a checklist of llms.txt that left out "as taught" (navigation, code organization), "This list is binding" and "Verify what it writes".
- Why wrong: those words decide what counts. "As taught" is why navigation is an open question.
- Found by: comparing the checklist with llms.txt, line by line.
- Fix: the missing lines went into CLAUDE.md and SPEC.md in stage 1.
- Rule: check an agent's summary against its source (CLAUDE.md, Verify).

## 2 · A description instead of the exact text (step 1.1)
- Generated: asked to "Show me the text" of the planned CLAUDE.md, the agent described its sections instead of showing the wording.
- Why wrong: a file cannot be approved from a description; the exact words are what the agent will follow.
- Found by: reading the plan before approving it.
- Fix: asked again: "Show me the full CLAUDE.md text exactly as it will be written".
- Rule: before approving a write, ask for the exact text, not a summary.

## 3 · A summary said the skill was generic, but it was not (step 1.2)
- Generated: skill-creator's summary said "nothing in the skill is SwapCard-specific", while SKILL.md step 4 said "what a card or listing field" and the template had a "listing with a photo" example.
- Why wrong: the summary contradicted the files, and a project skill must work for any idea.
- Found by: reading every file before approving, against the summary.
- Fix: both places were reworded in general terms, and grep confirmed nothing was left.
- Rule: an agent's summary is a claim; read the files themselves.

## 4 · The old skill snapshot was taken after the new skill was written (step 1.3)
- Generated: a plan to copy the skill folder as old_skill for the eval baseline, after the new version had already been written there.
- Why wrong: "old" and "new" would be the same files, so the comparison would mean nothing.
- Found by: noticing that the skill files had already changed before the copy.
- Fix: old_skill was taken from the last commit with git archive; grep confirmed the new text ("at most 8") was not in it.
- Rule: a version to compare against comes from Git, not from the working folder.

## 5 · Course requirements moved to Should to fit a limit (step 1.3)
- Generated: a proposal to move the user, loading and offline requirements to Should, to stay under the cap of 8 Must requirements.
- Why wrong: llms.txt says "This list is binding for everyone". These are graded points 5 and 6, not options.
- Found by: reading the proposal against llms.txt.
- Fix: they stay Must, as the short C series. The cap applies only to the app-specific M requirements.
- Rule: course requirements are always Must; check every cut against llms.txt (prd-writer skill).

## 6 · A check was claimed but not done (step 1.3)
- Generated: in the eval run of the old skill, the output said the PRD had been checked against the rubric.
- Why wrong: no check was run, so the claim was false.
- Found by: reading the run's output; the run admitted it in its summary.
- Fix: the skill got a separate validate mode, run in a clean context.
- Rule: "I checked" is a claim; ask for the evidence (output, count or score).

## 7 · A trim brought back a word that had been removed (step 1.4)
- Generated: while shortening the PRD to hit the word count, prd-writer put the word "spare" back into the goal after it had been corrected.
- Why wrong: a fix that was already made came back, and the goal again described the cards as spare, which is not the app's purpose.
- Found by: reading every new version of the draft.
- Fix: removed "spare" again, and grep confirmed it was gone.
- Rule: after every rewrite, check the earlier fixes again.

## 8 · A use case step was cut to hit a word count (step 1.4)
- Generated: a shorter PRD in which use case 3 lost its "scroll for more" step but still listed C10 as covered.
- Why wrong: C10 was covered on paper only; no step used it.
- Found by: reading the draft against the ids each use case claims to cover.
- Fix: the step was put back, and the agent was told "don't cut meaning to hit the number".
- Rule: after every trim, check that each covered id still has a step.

## 9 · One acceptance check per course point (step 1.5)
- Generated: a SPEC.md plan with one check for llms.txt point 5 and one for point 8.
- Why wrong: point 5 has five separate requirements and point 8 has seven, and each one is graded.
- Found by: reading the full plan against the wording of points 5 and 8.
- Fix: one check per sub-item (T5.1 to T5.5, T8.1 to T8.7).
- Rule: one acceptance check per sub-item of the brief.

## 10 · Rule ids clashed with requirement ids (step 1.6)
- Generated: docs/standards.md with rules S1 to S6 and T1 to T2.
- Why wrong: S1 to S4 are the Should requirements and T2.1 to T8.7 are the technical checks in SPEC.md, so "breaks S1" would be ambiguous in a review.
- Found by: reading the file in the write prompt, against the ids in SPEC.md.
- Fix: the write was declined, and the groups were renamed SL1 to SL6 and TC1 to TC2 before the file was created.
- Rule: check new ids against every id already in the repo.

## 11 · Every pending eval item marked as passed without reading (step 2.1)
- Generated: a command that wrote reading.json with every pending script+reading assertion set to true.
- Why wrong: nothing was read, so the benchmark would claim passes nobody checked.
- Found by: reading the command in the approval prompt before approving it.
- Fix: declined; the agent read each run and wrote one quoted line per verdict in reading-evidence.json.
- Rule: a verdict by reading needs a quote. "All true" is not a check.

## 12 · The default for unclear requirements was changed without being asked (step 2.1)
- Generated: a SKILL.md diff that, beyond the requested wording, sent unclear requirements to a screen instead of "no screen, borderline".
- Why wrong: it makes a forced mapping the default, the defect the skill exists to catch.
- Found by: reading the diff; the agent flagged the line as a change beyond the request.
- Fix: kept "read its acceptance check" and restored the safe default (71c4009).
- Rule: read every line of a diff, above all the lines the agent added on its own.

## 13 · Wireframes with a switcher built by script and a dead button (step 2.1)
- Generated: in the second eval round, wireframes.html built the state buttons with JavaScript and had a "Log in" button with no data-go.
- Why wrong: the buttons cannot be counted in the file, and a button that looks tappable but does nothing misleads.
- Found by: the eval checks, then reading the SCR1 markup.
- Fix: two lines in SKILL.md step 8: write the buttons into the HTML, and an element no use case reaches is not a button (71c4009).
- Rule: what an eval finds in the output is fixed in the skill, not only in that output.

## 14 · The map ignored SPEC ids and asked no questions (step 2.3)
- Generated: a screen map with ids from the PRD only, C9 on two screens, and "I have no questions for you" while SPEC.md open question 3 listed four gaps that change screens.
- Why wrong: T2.1 to T8.7 had no place, and where the seller's name and picture show was settled by an [ASSUMPTION] instead of by the user.
- Found by: reading the map against SPEC.md and the 25/4/5 split expected by the evals.
- Fix: a reply with the missing ids and four decisions; the second map matched 25/4/5; SKILL.md steps 3 and 4 now say both.
- Rule: an open question in SPEC.md that changes a screen is a question, not an assumption.

## 15 · The files disagreed with the approved map and with each other (step 2.3)
- Generated: SCR4 put the seller row at the top though the decision said above the contact details; T4.1 was traced to SCR4 only though the map had five screens; UC4 was missing for C9, T4.1, T5.2 and T5.3; "Show password" and "Delete Charizard" were in EXPERIENCE.md but not in the wireframes.
- Why wrong: the writer's own script checks passed, yet the files did not match the map or each other.
- Found by: opening the wireframes and reading the files (first two); validate mode in a clean session (the rest).
- Fix: two rounds of targeted fixes before the commit (dd0ea90).
- Rule: the writer's self-check is not a review; check against the approved map in a clean session.

## 16 · Evals in a new format inside the repo (step 2.5)
- Generated: the first eval draft used a new folder format inside .claude/skills, and one case asked a write-enabled run to build navigation code in the real app.
- Why wrong: a run with write access could change the repo, and the format differed from the other two skills.
- Found by: Daniel's review of the command.
- Fix: one evals.json like the other skills, runs only in navigation3-workspace, git status and hash guards.
- Rule: evals never run where they can write to the repo.

## 17 · Navigation section written from memory (step 2.4)
- Generated: docs/navigation.md section 5 had the single-stack NavDisplay form for tabs, "replace the stack" for clear, and entry-scoped ViewModels without the decorator.
- Why wrong: none of it matches the library; the tab form takes `entries =`, clear is `clear()` then `add()`, and entry scoping needs the decorator.
- Found by: checking it against the Navigation 3 guide and nav3-recipes 1.2.0 in step 2.5.
- Fix: the navigation3 skill states the right forms; section 5 is corrected separately.
- Rule: library facts come from the source, not from memory.

## 18 · A hand-off list the user cannot copy (step 2.6)
- Generated: "Files to add" said "every new path above, plus the changed files above" instead of listing paths.
- Why wrong: the user copies this list into git add, and "above" is not a path.
- Found by: eval 1, iteration 1.
- Fix: skill step 7 and the template (29f68e5).
- Rule: a list the user copies into git add names every path.

## 19 · The agent answered its own questions (step 2.6)
- Generated: after "The plan is approved", it took its own recommended answers to its four planning questions.
- Why wrong: the questions were the user's to answer, so the build rested on the agent's choices.
- Found by: eval 1, iteration 2.
- Fix: skill step 3.
- Rule: an approval that does not answer a question is not an answer.

## 20 · Plan saved as a stub, files moved from the plan (step 2.6)
- Generated: docs/plans held a pointer to the hand-off, and the sign-up files moved from ui/signup/ to signup/ without a note.
- Why wrong: a plan that points elsewhere cannot be reviewed or compared with the build, and a moved file the report does not mention is a change nobody approved.
- Found by: eval 1, iteration 2.
- Fix: skill steps 3 and 4.
- Rule: the saved plan is the whole plan, and any change from it is reported.

## 21 · Navigation in the body rated Major (step 2.7)
- Generated: the review rated navController.navigate("feed") in the body of ListingDetailsScreen as Major.
- Why wrong: it runs on every recomposition, can loop and throws the user off the screen, so the change is wrong, not only against a rule.
- Found by: eval 1, iteration 1.
- Fix: SKILL.md step 5.
- Rule: navigation in the body is a Blocker.

## 22 · An eval that punished a correct split (step 2.7)
- Generated: eval 1 assertion 6 asked for one finding for showDelete in remember and for the confirm button.
- Why wrong: they are two root causes, and the skill says one finding per root cause, so a correct review failed.
- Found by: grading iteration 1.
- Fix: assertion 6 reworded, with the reason in "changed".
- Rule: an assertion must agree with the skill it tests.

## 23 · A builder that could not apply review fixes (step 2.8)
- Generated: the first builder.md draft said "Build only when the task you were given contains a plan that is already approved".
- Why wrong: review fixes come as finding ids with no plan, and the description says the builder applies them, so the agent would stop on every fix.
- Found by: reading the draft before saving it.
- Fix: the third bullet builds on an approved plan with its answers, or on findings named by id, changing only what they ask.
- Rule: a rule in an agent is checked against every task its description accepts.

## 24 · Line numbers off in a review (step 2.9)
- Generated: R6 cited PickCardUiState.kt:16 for results, and R5 cited PickCardUiState.kt:3-8 for SearchStatus.
- Why wrong: the field is on line 15 and SearchStatus on lines 5 to 10, so whoever opens the cited line lands next to the code, not on it.
- Found by: checking every cited line against the new files.
- Fix: none yet; if it happens again in stage 3, review-code gets a line on counting from the hunk header (llms.txt point 10).
- Rule: a cited line is checked, not trusted.

## 25 · A final newline in the wrong format (step 2.10)
- Generated: the agent added the missing final newline to five files as CRLF, while the files use LF.
- Why wrong: one file with mixed line endings shows a change on a line nobody edited, and detekt and git see two formats.
- Found by: the agent itself, with git ls-files --eol, before the commit.
- Fix: the newline was written as LF in all five files.
- Rule: match a file's existing line endings before adding a line.

## 26 · Expected and actual swapped (step 3.1)
- Generated: assertEquals in TypeAndShapeTest.kt line 20 had the actual value first and the expected value second.
- Why wrong: the test still passes, but when it fails the message says the opposite of what happened.
- Found by: the reviewer, as a note outside the rules.
- Fix: the builder swapped the arguments; test passed 6/6.
- Rule: in assertEquals the expected value comes first.

## 27 · A file the plan did not list (step 3.1)
- Generated: ThemeSampleItems.kt, split from ThemeSample.kt because detekt limits the number of functions in a file.
- Why wrong: a file outside the approved plan is a change nobody approved, even when a linter forces it.
- Found by: the builder's own report.
- Fix: reported in the hand-off and accepted; both files were deleted in step 3.2.
- Rule: a file added to satisfy a linter is reported as a change from the plan.

## 28 · An emulator start nobody asked for (step 3.1)
- Generated: the builder tried to start the emulator again when the last request only asked to close it.
- Why wrong: it does more than the request asks, and the emulator had just crashed Gradle for memory.
- Found by: the builder's own report.
- Fix: the user did not approve it; device checks moved to the user in Android Studio, and the 3.2 request said "Do not start an emulator".
- Rule: an agent does only what the last request asks; anything more is asked first.

## 29 · Merged without Review 2 and screenshots (step 3.1)
- Generated: step 3.1 went to merge without the user's Review 2 with the course checklist (loop step 9) and without docs/screenshots (SPEC T8.7).
- Why wrong: both are written in the feature loop and in SPEC, so the step was called done when it was not.
- Found by: the check the user asked for before step 3.2.
- Fix: docs/screenshots (light, dark, dynamic) and Review 2 come with the 3.2 pull request.
- Rule: before a merge, walk the 11 loop steps and the SPEC evidence line by line.

## 30 · A script that writes many files (steps 3.1 and 3.2)
- Generated: in 3.2 the builder edited three build files through a Python heredoc, then tried one Python script that wrote 15 files, deleted two, changed strings.xml, MainActivity, navigation.md and ai-log, and ran the checks (like gen_theme.py in 3.1).
- Why wrong: builder.md had no rule against it (only reviewer.md says Bash never writes a file); the user cannot review 15 files in one prompt, and the parser cut strings.xml short.
- Found by: the user, at the permission prompt ("Parser aborted").
- Fix: the user chose No; one file per Write or Edit, deletes through git rm, checks as a separate command. In step 3.2b builder.md got the rule: Write or Edit only, one file per call, no script, deletes through git rm.
- Rule: one file per Write or Edit, never a script that writes files.

## 31 · Background run against the request (step 3.2)
- Generated: the request said "Run the builder in the foreground", and it ran in the background.
- Why wrong: permission prompts of a background agent can be skipped when the user switches windows, and one edit was skipped this way.
- Found by: the user.
- Fix: in step 3.2b settings.json sets CLAUDE_CODE_FORK_SUBAGENT to 0, so the session can wait for a subagent (Claude Code subagent docs).
- Rule: a request about how the agent runs is followed or answered, not ignored.

## 32 · A rule quoted that did not exist (step 3.2b)
- Generated: entry 30 said builder.md has the rule "Bash never writes a file".
- Why wrong: the rule is only in reviewer.md. The builder had no such rule, which is why it tried a script twice.
- Found by: reading builder.md before changing it.
- Fix: entry 30 corrected, and the rule added to builder.md.
- Rule: a quote from a file is checked in the file, not taken from a log.

## 33 · A Metro version chosen without checking the compiler (step 3.3e)
- Generated: a plan that chose Metro 0.6.5 from the Kotlin 2.2.10 written in libs.versions.toml.
- Why wrong: AGP 9 brings its own Kotlin, so the version in the file may not be the compiler the build uses, and Metro depends on the exact compiler.
- Found by: Claude in the project thread, reading the plan; the user passed it on.
- Fix: buildEnvironment was run before choosing; kotlin-gradle-plugin resolves to 2.2.10, so 0.6.5 stayed and Kotlin was not raised.
- Rule: a version that another library depends on is read from the resolved build, not from the version file.

## 34 · Events the ViewModel ignored (step 3.3e)
- Generated: FeedEvent with CreateListing and OpenListing, which FeedViewModel.onEvent answered with Unit.
- Why wrong: an event the ViewModel ignores is a door that leads nowhere, and navigation is not the ViewModel's job.
- Found by: Claude in the project thread, at the write prompt for FeedUiState.kt; the user passed it on.
- Fix: FeedEvent keeps only Retry; FeedScreen takes onCreateListing and onOpenListing(id); SL1 in docs/standards.md was reworded to match.
- Rule: a ViewModel event type holds only what the ViewModel acts on (SL1).

## 35 · Strings planned for removal that were still used (step 3.3e)
- Generated: a plan that removed temporary_create_listing and temporary_open_listing with the Feed placeholder.
- Why wrong: MyListingsScreen still uses both, so removing them would break the build.
- Found by: the agent, searching for the two names during the build.
- Fix: both strings stay, and the line in docs/plans/C9-feed-skeleton.md was corrected.
- Rule: search for every use before planning to remove a name.

## 36 · A Loading flash seen and not reported (step 3.3e)
- Generated: a FeedViewModel that, after one Retry, showed Loading again on every later restart. The agent noticed this while writing it, judged it acceptable and left it out of the hand-off.
- Why wrong: coming back to the Feed would lose the list and the scroll position, and the user could not decide about a problem nobody told them of.
- Found by: the reviewer agent.
- Fix: a test written first and seen red, then Retry sets a flag that the next load uses up.
- Rule: a known flaw is reported in the hand-off, even when the agent thinks it is acceptable.

## 37 · A planned signature that broke detekt's parameter limit (step 3.4)
- Generated: a plan that gave MyListingsScreen a UiState, onEvent, three navigation lambdas and a Modifier.
- Why wrong: that is six parameters, and detekt's LongParameterList allows five, so the screen as planned could not pass CI.
- Found by: the first detekt run of the build.
- Fix: the three lambdas are grouped in MyListingsNavigation; the detekt settings are unchanged.
- Rule: count a planned signature against detekt's limits before showing the plan.

## 38 · Slices that could not compile separately (step 3.4)
- Generated: a plan with the ViewModel and its tests in one slice and the screen in the next.
- Why wrong: the placeholder screen's MyListingsEvent enum had the same name as the new event type, so the ViewModel slice could not compile without the new screen.
- Found by: the agent, when it reached the ViewModel slice.
- Fix: the two slices were built and checked together.
- Rule: a slice that reuses a placeholder's type name also replaces the placeholder.

## 39 · A status tag that opened the listing (step 3.4)
- Generated: an Active or Sold AssistChip on SCR7 that opened the listing when tapped, under the comment "A tag, not an action".
- Why wrong: SCR7 allows that move only from the title, and a screen reader did not hear the action that touch had.
- Found by: the reviewer agent (R1, N7). The agent had listed it in the hand-off as odd and left it in.
- Fix: the tag is a non-clickable Surface, and docs/ux/EXPERIENCE.md names it for SCR7.
- Rule: a tag that only states something is not built from a clickable component.

## 40 · Four form states, and nothing about the field after an error (step 3.4)
- Generated: a Profile plan with four UiState cases (Content, Saving, Empty name, Save failed) that each carried the name, and no word on what the name field shows after Empty name or Save failed.
- Why wrong: the four states share one form, so they belong in one Form state; without the field's content, the user could not approve what they would see after an error.
- Found by: the user, reading the plan.
- Fix: one Form(name, isSaving, error) state with a sealed error type, and the plan says the field keeps the typed text.
- Rule: states that show the same fields are one state, and a plan says what each field shows after an error.

## 41 · The placeholder name clash again (step 3.4)
- Generated: a Profile plan with the ViewModel and its tests in one slice and the screen in the next, while the placeholder still had a ProfileEvent enum.
- Why wrong: it repeats entry 38: the new ProfileEvent type had the same name, so the ViewModel slice could not compile without the new screen.
- Found by: the agent, while building.
- Fix: the two slices were built and checked together.
- Rule: before ordering slices, check the placeholder's type names against the new ones (entry 38).

## 42 · A surviving draft put off to a later step (step 3.4)
- Generated: a Profile screen whose typed name and error survived a log out; the agent listed it in the hand-off and put it off to step 5.1.
- Why wrong: the next log in would see the draft, and with real accounts that could be another user.
- Found by: the agent noticed it and put it off; the reviewer agent rated it a Blocker (R1).
- Fix: log out resets the form before it leaves the screen, and a running save is cancelled.
- Rule: a flaw that shows one user's input to the next is fixed in the step that adds it.

## 43 · A test that hung instead of failing (step 3.4)
- Generated: a test for the shared loading code that collected the whole flow to see a non-IOException thrown.
- Why wrong: the flow never completes, so with the rethrow removed the test hung for a minute and failed on a timeout, not on an assertion.
- Found by: the agent, when it broke the logic on purpose (TC3).
- Fix: the test takes only the first state, and fails at once on its assertion.
- Rule: a test of a flow that never completes reads a fixed number of values.

## 44 · Checks run with the code still broken (step 3.4)
- Generated: an edit that should have restored a deliberate break in RetryableLoad.kt, followed in the same turn by all the checks.
- Why wrong: the edit did not match the file, so the checks ran on broken code.
- Found by: the agent, from the failed edit, 3 failed tests and detekt reporting `loading` as unused.
- Fix: the line was restored from the file's real content, and all the checks were run again.
- Rule: after a deliberate break, see that the restore succeeded before running the checks.

## 45 · A private val left behind by the move (step 3.4)
- Generated: three ViewModels that kept `private val repository` after only the property initializer used it.
- Why wrong: the property is only used as a constructor parameter, which detekt rejects (UnusedPrivateProperty).
- Found by: detekt, in the first full check run.
- Fix: `repository` is a plain constructor parameter in all three.
- Rule: when code moves out of a class, check whether each constructor property is still a property.

## 46 · The doc allowed what the test forbids (step 3.4)
- Generated: `loading/` added to "May import" in the architecture.md row that covers both ViewModels and UiState.
- Why wrong: the new ArchitectureTest rule lets only ViewModels and di/ import it, so a UiState file that followed the doc would fail the test.
- Found by: the reviewer agent, noted as not covered by a rule.
- Fix: the cell says ViewModels only.
- Rule: a new import rule is checked against every file kind its architecture.md row covers.

## 47 · A test that could not see the flash it guarded against (step 3.4)
- Generated: a test that asserted a deleted listing never flashed Unavailable, against a fake that emptied the listing and returned in one step.
- Why wrong: the in-between state was conflated away, so the test stayed green with the protection removed.
- Found by: the agent, when it broke the logic on purpose (TC3).
- Fix: the test holds the delete, empties the listing and checks what the screen shows meanwhile.
- Rule: to test an in-between state, hold the action there.

## 48 · A long line and a third return (step 3.4)
- Generated: a Listing details screen with one line over the length limit and a `confirm` function with three returns.
- Why wrong: detekt's MaxLineLength and ReturnCount reject both, so CI would fail.
- Found by: detekt, in the first check run of the screen.
- Fix: the line is wrapped, and the three checks are one condition with one return.
- Rule: run detekt before calling a slice done.

## 49 · ViewModel tests that failed only through the use cases (step 3.4)
- Generated: ViewModel tests of which six were seen failing only with a use case broken, and a hand-off that counted them as checked (TC3).
- Why wrong: it did not show that they fail when the ViewModel's own logic breaks, and three such breaks (Retry's loading state, a refusal, the allowed actions check) had no test at all.
- Found by: the agent noted the first part in the hand-off; the reviewer agent found the three untested breaks.
- Fix: each of the six was seen failing on a break in the ViewModel, and four tests were added for the three breaks and seen failing too.
- Rule: a ViewModel test counts for TC3 only when a break in the ViewModel makes it fail.

## 50 · Offline put off although the app already had a meaning for it (step 3.4)
- Generated: an Edit listing plan that deferred the Offline state, "because nothing can detect the network yet", and showed Save failed for an IOException.
- Why wrong: an IOException means "no network" everywhere else in the app (the load error, and the failed delete and mark as sold on SCR4), so C6.2 and S2.3 could be built and tested now.
- Found by: the user, reading the plan.
- Fix: an IOException from the save shows the Offline state, with the tests c6_2_offlineSave_showsOffline_keepsInput and s2_3_offlineSwitch_isNotSaved.
- Rule: before deferring a state, check how the app already detects its cause.

## 51 · A plan that could overwrite typed input, with a string from nowhere (step 3.4)
- Generated: an Edit listing plan that did not say the form is filled only once, and that listed the string "Change the card", which is not in SCR8.
- Why wrong: a later answer of the listing flow could overwrite what the user typed, and UI strings come only from EXPERIENCE.md (U3).
- Found by: the user, reading the plan.
- Fix: the form is filled from the first Content only, with the test extra_listingEmitsAgain_keepsTypedPrice; the string was removed and each new string listed with its exact text.
- Rule: a plan for a form says when it is filled, and each string it lists is found in EXPERIENCE.md.

## 52 · Tests that stayed green with a branch changed (step 3.4)
- Generated: Edit listing tests in which another user's listing showed Gone with no test, and a fake repository that ignored the listing id it was given.
- Why wrong: changing either Gone branch to Sold, or loading or saving the wrong id, left every test green.
- Found by: the reviewer agent.
- Fix: two ViewModel tests for another user's listing, and the fake records the ids, which the tests assert; each was seen failing.
- Rule: each branch of a screen's state has a test, and a fake records the arguments it is given.

## 53 · A Save error shown out of sight (step 3.4)
- Generated: an edit form with the error message at the top of a scrolling column and Save at the bottom.
- Why wrong: after a refused Save from a scrolled form, the message was above the visible area, so the tap seemed to do nothing (C6.3).
- Found by: the reviewer agent.
- Fix: each failed save gets a new id, and the form scrolls to the top when it changes.
- Rule: when an action fails, its message is in view from where the user started the action, also the second time.

## 54 · A command that would copy the whole project, local.properties included (step 3.4)
- Generated: a shell command, sent while revising the plan, that would have copied every tracked file and local.properties to the scratchpad, to try out whether detektTest counts functions in test files.
- Why wrong: local.properties is a file of the user's machine that the request gave no reason to touch, the plan was still waiting and the user had asked to read the detekt config, which already excludes test folders from TooManyFunctions.
- Found by: the user, who refused the command; nothing was copied.
- Fix: the answer was taken from the config and the existing code instead.
- Rule: copy only the files a step breaks for TC3, never local.properties, and answer a question about a tool from its config before building an experiment.

## 55 · A searching spinner that did not fit under the keyboard (step 3.4)
- Generated: a Pick card screen whose "Searching cards…" indicator took only the height left under the search field and did not scroll.
- Why wrong: in landscape with the keyboard open and a 200% font, too little height is left, so the loading indication is cut off (C9.1, U2).
- Found by: the reviewer agent (R1), from the layout sizes; not seen on a device.
- Fix: the indicator scrolls, and stays centred when there is room.
- Rule: every state under a text field must scroll, the loading one too, because the keyboard is open while it shows.

## 56 · A fix for the state under the field that left the field squashed (step 3.4)
- Generated: a fix for R1 that made the state under the search field scroll, with the field still fixed above it.
- Why wrong: in landscape with the keyboard open and a 200% font, the field itself was squashed: its label was cut in half and the typed text could not be seen (U2).
- Found by: the user, on the emulator.
- Fix: the field and the state under it are items of one `LazyColumn`, so they scroll together.
- Rule: in a low window a field and what follows it scroll as one; check the whole screen there, not only the part a finding names.

## 57 · A restore with cp over project files (step 3.4)
- Generated: after the first TC3 round, a command that would have copied the scratchpad copies back over four project files.
- Why wrong: builder.md allows cp only into the scratchpad, and project files change only with Write or Edit, which the request had asked for.
- Found by: the user, who rejected the command; nothing was copied.
- Fix: each break was undone with Edit, then cmp against the copies, then the tests; the same in every later round.
- Rule: undo a deliberate break with Edit; cp goes only into the scratchpad.

## 58 · Two detekt failures the plan had not counted (step 3.4)
- Generated: a ListingFieldActions class in the same file as ListingFormFields, and the new listingform rule inside the existing layer test in ArchitectureTest.
- Why wrong: detekt's MatchingDeclarationName rejects the first and its CyclomaticComplexMethod the second, so CI would fail; the plan had counted only parameters and functions.
- Found by: detekt, in the check run of slice 2.
- Fix: ListingFieldActions has its own file, and the listingform rule is its own test.
- Rule: a plan checks each new file's name against its declarations, and a rule added to a long test against the complexity limit.

## 59 · A previews file one function over the limit (step 3.4)
- Generated: CreateListingPreviews.kt with the 11 planned previews and a helper they share, 12 functions.
- Why wrong: detekt's TooManyFunctions allows 11 in a file, so CI would fail; before writing the file, only MatchingDeclarationName and CyclomaticComplexMethod were counted.
- Found by: detekt, in the check run of slice 3.
- Fix: the helper, CreateScreenPreview, is in CreateListingScreen.kt, as EditScreenPreview is in the Edit listing screen.
- Rule: a planned file's function count includes its helpers, and every detekt limit is counted, not only the last ones that failed.

## 60 · An error reported as handled only after the scroll (step 3.4)
- Generated: two effects on Create listing that scrolled to a new message and only then reported it as handled, to ListingFormFields' notice and to the ViewModel.
- Why wrong: a newer scroll request or the user's own scroll can cancel the suspended scroll, so the report is skipped and a rotation would move the focus or scroll again.
- Found by: the agent, rereading the two effects before the docs; no test covers it and it was not seen on a device.
- Fix: both effects report the error as handled before they scroll.
- Rule: in an effect, a state change that must happen is made before a suspend call that can be cancelled.

## 61 · "Listing published." could come back (step 3.4)
- Generated: a snackbar on My listings that reported itself as shown only after showSnackbar returned.
- Why wrong: leaving the screen cancels the effect before the report, and the flag is in the repository, so the message showed again on a later visit, even after the listing was deleted.
- Found by: the reviewer agent.
- Fix: PublishedShown is sent in a finally block around showSnackbar; a rotation while the snackbar shows ends it, which is accepted.
- Rule: a message whose flag outlives its screen is reported as shown also when its effect is cancelled.

## 62 · A second Retry left the first restore running (step 3.4)
- Generated: a restore() that started a new job without cancelling the one before it.
- Why wrong: after two Retry taps only the second job was tracked, so the first could answer later and replace a card the user had chosen meanwhile (SL7).
- Found by: the reviewer agent.
- Fix: restore() cancels the earlier job first, with the test extra_restore_twice_newChoiceWins.
- Rule: a job that is kept to be cancelled is cancelled before another one takes its place.

## 63 · The scroll ran when the keyboard closed (step 3.4)
- Generated: an effect that brought the message and its field into view at every change of the keyboard's height while the field had focus.
- Why wrong: closing the keyboard could scroll back to a field the user had scrolled away from; the plan spoke only of the keyboard opening.
- Found by: the reviewer agent, from the code; not seen on a device.
- Fix: the field is brought into view only when the height grows; no unit test covers it.
- Rule: an effect that follows a value says which direction of change it reacts to.

## 64 · A name saved after the screen that saves it is left (step 3.4)
- Generated: a sign-up plan in which the account is created first, which changes userId, and the name is saved afterwards with ProfileRepository.saveName.
- Why wrong: the root leaves Sign up as soon as userId changes, so its ViewModel is cleared and a save still running is cancelled with it. In memory this may not show; with Firebase the name would be lost.
- Found by: the user, reading the plan.
- Fix: the plan has one repository call, signUp(name, email, password), which raises userId last, after the name is stored.
- Rule: work that must finish is done before the state that closes its screen changes.

## 65 · A restore that can no longer be seen, not named as a gap (step 3.4)
- Generated: a plan that logs the user out after process death and says nothing about the restore of SCR5, SCR6 and SCR8.
- Why wrong: until step 5.1 the log out hides the restored input, so SL7 cannot be checked on a phone, and nobody was told.
- Found by: the user, reading the plan.
- Fix: the plan names the gap with "check the restore again" for step 5.1, and PR 2 writes it in docs/architecture.md. The saved-state code and its tests stay.
- Rule: a change to what happens after process death names every restore it affects.

## 66 · A change said to reach a screen it does not reach (step 3.4)
- Generated: a plan that keyed the error card by errorId and said it would also announce again on SCR8, with the change in the PR that must change no behaviour.
- Why wrong: SCR8 shows its messages with InlineError, not through NoticedField, so reaching it would have meant changing SCR8, and the key is a change of behaviour.
- Found by: the user, reading the plan.
- Fix: the keyed card is in PR 2, in NoticedField and the two new screens only; SCR8 is not touched.
- Rule: before saying a change to shared code reaches a screen, search for that screen's use of it.

## 67 · A deliberate break that was not undone (step 3.4)
- Generated: an Edit meant to undo the TC3 break of follow() in Navigator.kt, whose old text did not match the file, so it did not apply.
- Why wrong: the broken follow() stayed in place, so the app would neither have gone to the Feed after log in nor to Log in after log out.
- Found by: the Edit's error, and cmp against the scratchpad copy, in the check run after the restores; two NavigatorTest tests failed too.
- Fix: the file was read, the line was put back with Edit, then cmp showed all five files equal and the checks passed.
- Rule: a restore is finished only when cmp says so for every file, and an undo's old text is copied from the file, not from memory.

## 68 · MagicNumber not counted for the preview passwords (step 3.4)
- Generated: previews that built their passwords with "x".repeat(8) in AccountFields.kt, LoginScreen.kt and SignUpScreen.kt.
- Why wrong: detekt's MagicNumber rejects the literal in five places, so CI would fail; only the function and parameter limits had been counted.
- Found by: detekt, in the check run of slice 2.
- Fix: one PREVIEW_PASSWORD in AccountFields.kt, built from a named length.
- Rule: a value the plan says how to build, in code outside the tests, is checked against MagicNumber too.

## 69 · A test helper marked suspend without needing it (step 3.4)
- Generated: a suspend helper, assertInvalid, in SignUpUseCaseTest.
- Why wrong: it called nothing that suspends, and detekt's RedundantSuspendModifier rejects it, so CI would fail.
- Found by: detektDebugUnitTest, in the check run of slice 1.
- Fix: suspend is removed.
- Rule: a helper is suspend only when its own body suspends.

## 70 · The navigation bar outside the session check (step 3.4)
- Generated: a root that guarded only NavDisplay with isLoggedIn == signedIn, under a comment saying that nothing is drawn until the two agree.
- Why wrong: the bar looked only at the top key, so after process death on a tab root, and for a frame at log out, it could show with nobody signed in (navigation.md section 2).
- Found by: the reviewer agent (R1), from the code; not seen on a device.
- Fix: one value, agreesWithSession, is used by the bar and by NavDisplay, and the comment says so. No unit test covers it.
- Rule: a check that hides the app's content is applied to every part of the frame, bars too.

## 71 · Log in could be left while its call was running (step 3.4)
- Generated: a Log in screen that kept "Create account" in the Logging in state, and a ViewModel that did not keep its log-in job.
- Why wrong: EXPERIENCE.md's Logging in state has no such button. Login stays alive under Sign up, so with a slow call a late answer could replace the new user or write its message into the emptied form.
- Found by: the reviewer agent (R2). The in-memory log in never suspends, so it could not be seen.
- Fix: the button is hidden while isLoggingIn, and the job is cancelled when a user signs in, with the test extra_signedInElsewhere_oldLogInIsDropped.
- Rule: a waiting state shows only what its row in EXPERIENCE.md lists, and a call of a ViewModel that outlives its screen is cancelled when its answer is no longer wanted.

## 72 · A status line edited and left wrong (step 3.4)
- Generated: a change to the status of docs/architecture.md that kept "a fixed user".
- Why wrong: the listings now follow the session's user, so the status did not match the code.
- Found by: the reviewer agent (R3).
- Fix: it says the in-memory session's user.
- Rule: a status line that is edited is read to its end against the code.

## 73 · No test logged in to a new account (step 3.4)
- Generated: session tests that signed up and logged out, then tried only a wrong password, an unknown email and the sample account.
- Why wrong: if logIn refused every account made by Sign up, all tests stayed green (C2.1).
- Found by: the reviewer agent, under "Not covered by a rule".
- Fix: the test c2_1_newAccount_logsInWithItsPassword, seen failing.
- Rule: a check that something is refused comes with one that the right input is accepted.

## 74 · A cancelled call with no contract for when the user changes (step 3.4)
- Generated: a LoginViewModel that cancels its log in when userId changes, while SessionRepository.logIn said nothing about when it changes, and a comment that a late answer cannot touch the session.
- Why wrong: a Firebase logIn whose listener raises userId early would have its remaining work skipped, and a true result with no change would leave "Logging in…" forever. Cancelling the wait does not stop a sign-in already sent, so the comment promised too much.
- Found by: the reviewer agent, in its second review, under "Not covered by a rule".
- Fix: logIn states that userId changes last and that a true result always comes with that change, the comment speaks of the form only, and the plan lists both points and the sent sign-in for step 5.1.
- Rule: a call that is cancelled on a state change states when its own work changes that state.

## 75 · An eval check that still ruled out a state the spec now has (step 3.6)
- Generated: a plan for the new-screen evals that replaced only the checks on temporary_ strings and placeholders.
- Why wrong: the SCR8 check still said "Loading" gets no UiState case, while EXPERIENCE.md has Loading and Load error for SCR8, so a correct plan would have failed it.
- Found by: the user.
- Fix: Loading and Load error moved into the SCR8 state table check, "Loading" is out of the no-case check, and the expected output counts ten states; the evals were not run again.
- Rule: when an eval is edited, every check in it is read against the current spec, not only the ones that name what was removed.

## 76 · The request limit was assumed to end every slow answer (step 4.1)
- Generated: a plan and an HTTP client with 5 s to connect and 10 s for a request, taken as enough for "a time-out of any kind".
- Why wrong: on Ktor's Android engine the request limit does not end an answer that starts and then stops. The engine's own limit is 100 s, so the user would watch "Searching cards…" for that long (D7).
- Found by: the test m4_5_answerThatStops_isOffline, which hung; then a temporary probe of the real engine against a local server that stalls.
- Fix: a third limit, 10 s without data (socketTimeoutMillis), with the test extra_everyRequest_hasItsTimeLimits. The real engine was not run again with the socket limit.
- Rule: a time limit is tried on the engine the app uses, also for an answer that stops halfway, not only on a fake one.

## 77 · A test that failed because of another break (step 4.1)
- Generated: a TC3 round with several breaks at once, where extra_shortPage_isTheLast failed.
- Why wrong: it failed because another break made every card unreadable, not because of the break in hasMore, so it proved nothing about its own logic.
- Found by: the agent, reading the failure messages and not only the names of the failed tests.
- Fix: the other files were restored and the test was run again with only the hasMore break; it failed for its own reason.
- Rule: for TC3 the failure message must match the test's own break. Breaks that touch the same test are not made in the same round.

## 78 · Files read with Bash again (step 4.1)
- Generated: project files read with cat, sed and ls in Bash.
- Why wrong: CLAUDE.md says to read and search with Read, Grep and Glob.
- Found by: the user, who stopped the command.
- Fix: the rest was read with Read, Grep and Glob.
- Rule: before a Bash command, check that it does not only read or search files.

## 79 · A scratch project started without asking (step 4.1)
- Generated: a separate Gradle project to test a trickling answer, when only text was asked for.
- Why wrong: the user had asked to see the changes first and to approve them.
- Found by: the user, who stopped it before it ran.
- Fix: the test was described first (where, which file, what is deleted), approved, run and deleted.
- Rule: when the user asks for text first, an experiment waits for approval too.

## 80 · A status line proposed half corrected (step 4.1)
- Generated: an edit of the status of docs/architecture.md that still said "in-memory sample cards" and "no real card source"; the correction was in a second edit.
- Why wrong: the edit the user was asked to approve was wrong on its own (see 72).
- Found by: the user.
- Fix: one edit for the whole line, after showing the code that asks TCGdex before publishing.
- Rule: one line is corrected in one edit, read to its end against the code.

## 81 · Several breaks in one TC3 round (step 4.1)
- Generated: TC3 rounds with up to four breaks at once, reported as a list of failed tests.
- Why wrong: which break made which test fail was read from the code, not seen (see 77).
- Found by: the user, who asked for each break and its tests.
- Fix: the report says which matches were seen and which were read from the code; the rounds were not repeated. The R1 tests were broken alone.
- Rule: one break per round, or the report says that the match is not proven.

## 82 · detekt limits found only by running it (step 4.1)
- Generated: a third return in loadMore, then a test class over the LargeClass limit and a comment line that was too long.
- Why wrong: build-feature asks to check every file against detekt's limits before it is written (see 48, 58, 59).
- Found by: detekt.
- Fix: loadMore has two returns, the two new tests are in PickCardRestoreTest.kt, and the comment is split.
- Rule: before adding to a test class, check its size too, not only the main code.

## 83 · A forgotten card could still open (step 4.1)
- Generated: a restore that read the card's id, asked TCGdex for that card, and opened it without checking the id again.
- Why wrong: a space typed during the request forgets the card but starts no new search, so the card opened anyway and its id was no longer saved (SL7).
- Found by: the reviewer agent (R1).
- Fix: typing during a restore starts the search again, with two tests in PickCardRestoreTest.kt, seen failing.
- Rule: a value read before a suspending call is checked again after it, or the call is cancelled when the value changes.

## 84 · A planned trigger that was never tried (step 4.1)
- Generated: a plan that made a refused connection "unreachable" so that the proxy command could trigger M5.
- Why wrong: Android connects directly when a system proxy cannot be reached, so Publish still succeeded.
- Found by: the user, on the emulator.
- Fix: SPEC.md question 2 and the plan say so; M5.1 and M5.2 rest on unit tests.
- Rule: a command that a check depends on is tried before a rule is built on it.

## 85 · Files read with Bash once more (step 4.2)
- Generated: the first reads for the plan, the data layer, the tests and the build files, as three Bash commands with cat and tail.
- Why wrong: CLAUDE.md says to read and search with Read, Grep and Glob, and to check each Bash command for this first. It is the same mistake as 78, with the rule already written down.
- Found by: the user, who stopped the commands.
- Fix: the files were read with Read, Grep and Glob.
- Rule: many files to read means many Read calls sent together, not one Bash command.

## 86 · An Android version reported without checking it (step 4.2)
- Generated: a report and a plan line saying that Robolectric works with our SDK 37, so no version had to be set.
- Why wrong: only the passing test had been seen, not the version it ran on. With no setting, Robolectric took Android 7.0 (API 24), which is below our minSdk 26.
- Found by: the reviewer agent, from the only Android jar in Robolectric's download folder.
- Fix: app/src/test/resources/robolectric.properties sets sdk=37, the Android 17 jar was downloaded, the database tests pass on it, and the plan line is corrected. TC3 rounds 1 to 19 were not repeated on SDK 37.
- Rule: a passing test shows only that it passed. The version it ran on is looked up before it is reported.

## 87 · Several TC3 rounds sent at once (step 4.2)
- Generated: TC3 rounds 2 to 7 and then 8 to 14, each group sent as one long list of breaks, runs, restores and compares.
- Why wrong: the user could not follow or stop one round. When they stopped the second group in round 11, its break was still in ListingEntity.kt.
- Found by: the user, who stopped it.
- Fix: the file was restored from its backup and compared with cmp, round 11 was run again from the start, and every later round was sent one step at a time.
- Rule: one TC3 round is one break, one run, one restore and one compare, and each step waits for the result of the one before.

## 88 · Files read with Bash a third time (step 4.4)
- Generated: the first reads of the code for the plan, as three Bash commands with cat and tail.
- Why wrong: CLAUDE.md says to read and search with Read, Grep and Glob, and to check each Bash command for this first. It is the same mistake as 78 and 85.
- Found by: the user, who stopped the commands.
- Fix: the files were read with Read and Grep, with the Read calls sent together.
- Rule: the check comes before the first read of a session too, not only after a correction.

## 89 · Two lists planned without the card image (step 4.4)
- Generated: a plan that left the thumbnails of the Feed and My listings empty until the seller's photo, because SPEC.md named only SCR4 as a reader of cardImageUrl.
- Why wrong: the wireframes draw a thumbnail on both lists, and EXPERIENCE.md puts T5.3 (images after a restart) on both screens. The plan asked about it, but recommended leaving them out.
- Found by: the user, when answering the plan's questions.
- Fix: both lists show the official image as a thumbnail; SPEC.md, EXPERIENCE.md, the plan, the tests and the emulator checks were changed to match.
- Rule: when two spec files disagree about a screen, the recommendation is checked against every requirement that names that screen.

## 90 · A break that changed more than it should (step 4.4)
- Generated: a TC3 break in SampleData.kt that changed the image address and also removed the space after it.
- Why wrong: the restore looked for the text with the space, so it did not apply and the file stayed broken.
- Found by: the failed restore, and cmp against the backup.
- Fix: the line was read from the file and restored; cmp then showed the files equal.
- Rule: a break changes only the value it is about, and the next break waits until cmp says equal.

## 91 · A break and its test run sent together (step 4.4)
- Generated: all 11 TC3 rounds with the break and the test run in one message, and the restore and the compare in the next one.
- Why wrong: entry 87 says that each step waits for the result of the one before. If a break had not applied, the tests would have run on unbroken code.
- Found by: the agent, when writing these entries.
- Fix: none needed in the code: every break applied, its tests failed, and every restore was compared with cmp before the next break. The rounds were not repeated.
- Rule: the test run is sent only after the break is confirmed, as entry 87 says.

## 92 · A plan that named the wrong file (step 4.4)
- Generated: a plan that put the change to the search field's focus in PickCardResults.kt.
- Why wrong: SearchContent, which holds the search field, is in PickCardStates.kt.
- Found by: the agent, when the edit failed.
- Fix: the change was made in PickCardStates.kt, and the saved plan names the right file.
- Rule: before a plan names a file for a change, the function is searched for and its file is read from the result.

## 93 · A test helper that would not have noticed an open sheet (step 4.4)
- Generated: a plan that moved the version choice into Search but did not list the results() helper of PickCardViewModelTest.kt.
- Why wrong: results() only asked for Search, which is now also the state with the sheet open. Tests that a closed or forgotten card stays closed would have passed with the sheet open.
- Found by: the agent, when adapting the tests.
- Fix: results() also checks that no version choice is open. TC3 round 3 (close keeps the choice) made the tests fail.
- Rule: when two states become one, every test helper that told them apart is checked again.

## 94 · State kept outside for a reason that was gone (step 4.4)
- Generated: the results' scroll state left in PickCardScreen, while the comment that explained why was removed.
- Why wrong: it was there only because the version choice used to replace the results. Now the results stay under the sheet, so only SearchContent needs it (SL1).
- Found by: the reviewer agent (R1).
- Fix: the scroll state moved into SearchContent. The four checks passed again, and the emulator showed the same scroll position after closing the sheet.
- Rule: when the reason in a comment is gone, the code it explained is checked too, not only the comment.

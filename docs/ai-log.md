# AI log

The main prompts, step by step, with the Claude Code session they ran in. Quoted prompts are exact; the others are marked as summaries.

| Date | Step | Session | Mode | Main prompt | Result |
|---|---|---|---|---|---|
| 15.12.2026 | 0.8 | 0.8 requirements checklist | manual | "Read llms.txt. Turn the requirements into a checklist. Change no files." | A checklist; three omissions found (REVIEW_LOG 1) |
| 15.12.2026 | 1.1 | 1.1 CLAUDE.md | plan | Summary: read llms.txt and plan a first CLAUDE.md; seven corrections given in one comment | CLAUDE.md (3cc54f7); REVIEW_LOG 2 |
| 15.12.2026 | 1.2 | 1.2 prd-writer | manual | Summary: use skill-creator to build the prd-writer skill | prd-writer skill (2be350b); REVIEW_LOG 3 |
| 15.12.2026 | 1.3 | 1.2 prd-writer | manual | Summary: write evals for prd-writer (our idea, an Instagram-like idea, a vague idea) and compare with and without the skill | Evals and a tighter skill (e274884); REVIEW_LOG 4 to 6 |
| 16.12.2026 | 1.4 | 1.4 PRD | manual | "/prd-writer", then validate in a clean context (/clear) | docs/PRD.md, 28/30 (58e172f); REVIEW_LOG 7 and 8 |
| 16.12.2026 | 1.5 | 1.5 SPEC.md | plan | "Read docs/PRD.md, CLAUDE.md and llms.txt. Plan SPEC.md at the repo root: the working spec you read before building any feature. Keep the PRD ids..." | SPEC.md (c01dad7); REVIEW_LOG 9 |
| 16.12.2026 | 1.6 | 1.6 standards.md | plan | "Plan docs/standards.md, the coding standards CLAUDE.md already points to..." with the rules from lectures 2 to 5 | docs/standards.md (99c4dd7); REVIEW_LOG 10 |
| 16.12.2026 | 1.7 | 1.7 logs | manual | This prompt: create REVIEW_LOG.md and docs/ai-log.md | These two files |
| 16.12.2026 | 1.8 | 1.8 settings | manual | Summary: create .claude/settings.json with deny rules for git commit, push, merge, reset --hard and secret files | .claude/settings.json (1ebec4d) |
| 16.12.2026 | 1.9 | 1.8 settings | manual | "In .claude/skills/prd-writer/evals/evals.json, line 10, replace ... with "I have approval for a solo submission."" | Solo approval wording fixed |
| 17.12.2026 | 2.1 | 2.1 ux-spec | manual | Summary: use skill-creator to build the ux-spec skill; add "UI language: English." to CLAUDE.md first | CLAUDE.md line (672d2ba); ux-spec skill (330312c) |
| 17.12.2026 | 2.1 | 2.1 ux-spec | manual | Summary: run three evals with and without the skill, then a second round with the skill only; "No. Writing every pending item as true is not reading..." | Skill 35/40, without 10/35; tighter skill (71c4009); REVIEW_LOG 11 to 13 |
| 17.12.2026 | 2.3 | 2.3 ux-spec run | manual | "/ux-spec Use the Material Theme Builder export at docs/ux/material-theme.json for the colours, exactly as exported.", then a corrected map with four decisions and three fixes after review | docs/ux EXPERIENCE.md, DESIGN.md, wireframes.html (dd0ea90); REVIEW_LOG 14 and 15 |
| 17.12.2026 | 2.3 | 2.3 ux-spec validate | manual | "/ux-spec validate docs/ux against the PRD and SPEC.md. Report only. Do not change any file." | 40/40 with three suggested fixes, applied afterwards in the same session; SPEC.md open question 3 answered (dd0ea90) |
| 17.12.2026 | 2.3 | 2.3 ux-spec validate | manual | "Make exactly these edits..." to SKILL.md steps 3 and 4 after REVIEW_LOG 14 | ux-spec asks SPEC open questions and sorts every SPEC id |
| 17.12.2026 | 2.4 | 2.4 navigation | manual | Plan the navigation graph from docs/ux/EXPERIENCE.md and SPEC.md; eight questions answered by Daniel, with answers drafted by Claude (chat) from the course requirements | docs/navigation.md, one fix in docs/ux/EXPERIENCE.md (b60d2fc) |
| 17.12.2026 | 2.5 | 2.5 navigation3 | manual | Lecture 6 prompt 2.1, with three lines for SwapCard (point to docs/navigation.md, check its section 5, stop before evals) | navigation3 skill (0bf9a4f); evals 11/13 with the skill, 8/13 without; 10/13 without after eval 3 was reworded |
| 17.12.2026 | 2.5 | 2.5 navigation3 | manual | Summary: two skill lines and one eval rewording after iteration 1, with the reason in evals.json | this commit; REVIEW_LOG 16 and 17 |
| 17.12.2026 | 2.5 | 2.5 navigation3 | manual | Summary: iteration 2 with the skill only, then docs/navigation.md section 5 corrected from the step 2.5 findings and the SCR5/SCR6 draft decision | evals 12/13 with the skill (iteration 2); this commit |
| 18.12.2026 | 2.6 | 2.6 build-feature | manual | Lecture 6 prompt 2.2, with SwapCard notes (commands from CLAUDE.md, the spec files, a dependent open question is a gap, no commit, evals in one evals.json, no runs) | build-feature skill (e2a1748) |
| 18.12.2026 | 2.6 | 2.6 build-feature | manual | Summary: evals in throwaway git clones outside the repo, then three skill lines and one eval rewording with the reason in evals.json | iteration 1, turn 1: 13/17 with the skill, 9/17 without; the build (with the skill only): 8/11; fixes (29f68e5) |
| 18.12.2026 | 2.6 | 2.6 build-feature | manual | Summary: iteration 2, eval 1 with the skill only, then four skill lines from its findings, not run again | eval 1: 12/15 (9/15 in iteration 1); this commit; REVIEW_LOG 18 to 20 |
| 18.12.2026 | 2.7 | 2.7 review-code | manual | Lecture 6 prompt 2.3, with SwapCard notes (rules by pointer to CLAUDE.md, standards.md and navigation.md, a BUG rule, never edit, no runs) | review-code skill (ed75d55) |
| 18.12.2026 | 2.7 | 2.7 review-code | manual | Summary: iteration 1, three evals with and without the skill in throwaway git clones, then one skill line and two eval rewordings with the reason in evals.json; not run again, step 2.9 tests the reviewer on a new diff | 27/30 with the skill, 13/30 without; no run edited a file, the baseline included; this commit; REVIEW_LOG 21 and 22 |
| 18.12.2026 | 2.8 | 2.8 agents | manual | Lecture 6 prompt 2.4, with SwapCard notes (role only in the body, the procedure stays in build-feature, a subagent writes the plan and stops, never commits) | .claude/agents/builder.md |
| 18.12.2026 | 2.8 | 2.8 agents | manual | Lecture 6 prompt 2.5, with SwapCard notes (disallowedTools Edit and Write, a hand-off claim is not evidence, Bash never writes a file) | .claude/agents/reviewer.md; both agents listed by lecture 6 prompt 1.1 |
| 18.12.2026 | 2.9 | 2.9 reviewer test | manual | Lecture 6 prompt 2.6 with our own diff: "@agent-reviewer Review C:\...\step-2.9\pick-card-slice1.diff as if it were a pull request. The pull request description is at the top of the file." | 7 of 7 planted problems, no wrong finding; docs/reviews/step-2.9/; REVIEW_LOG 24 |

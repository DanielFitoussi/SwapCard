---
name: prd-writer
description: Turns an app idea into a short, defensible PRD at docs/PRD.md for the Android final project, or scores an existing docs/PRD.md against a rubric without changing it. Use whenever the user wants to write, draft, start, redo or sharpen a PRD, product requirements, project definition, Stage 1 requirements, or "what my app does and why", even if they only say "I have an app idea" or "help me define my project". Also use for "validate", "score", "check" or "review" the PRD (validate mode, read-only). Not for screens, architecture, SPEC.md or code.
---

# prd-writer

Produces `docs/PRD.md`: about two pages, in English, that a student can defend in front of a lecturer. Every line has to be something the student can explain and show on a phone. A PRD that sounds impressive but cannot be defended is worse than a short honest one, so the whole skill is built around staying small, grounded and provable.

There are two modes. Pick by what the user asked:

- **Write mode** (default): interview, then draft `docs/PRD.md`.
- **Validate mode**: the user asks to validate, score, check or review the PRD. Read-only. Jump to "Validate mode" below.

Bundled references, read them when the step says so:

- `references/course-rules.md`: the course's threshold rules and Stage 1 deliverables, copied from `llms.txt`. Read before drafting or validating.
- `references/prd-template.md`: the structure and the EARS patterns. Read before drafting.
- `references/rubric.md`: the scoring rubric. Read in validate mode, and skim it before finishing a draft so the draft already meets it.

## Write mode

### 1. Gather what is already known

Look for `llms.txt`, `CLAUDE.md`, `SPEC.md` and any existing `docs/PRD.md` in the project. The student should never be asked something the repo already answers, because their time is the scarce resource. If `docs/PRD.md` exists, tell the user and ask whether to replace it or revise it. Do not overwrite silently, since they may have edits you cannot see.

If `llms.txt` is present, treat it as the source of the course rules and check that `references/course-rules.md` still matches it. The brief wins over the copy.

### 2. Listen first

Ask exactly one open question, such as: "Tell me about the app idea: who is it for, and what should be different for them once it exists?" Then stop and wait. An open question lets the student say what matters to them in their own words, and a list of questions up front would steer them toward your framing instead.

If the idea is already described (in the prompt, `CLAUDE.md` or `SPEC.md`), skip the question and play it back instead.

### 3. Play it back

In three to five lines, say what you heard: the user, the problem, the one thing the app does, and anything you are unsure about. Ask the student to correct it. Playing back catches misunderstandings while they are cheap, and it shows the student that the PRD will be built on their idea, not yours.

### 4. Ask at most five questions

Ask only what the student alone can answer: their intent, their taste, who the real users are, which trade-off they prefer, what they are willing to leave out. Number them and ask them together.

Look up everything else instead of asking: course rules (the references and `llms.txt`), what terms in the idea's domain mean, how similar apps work, whether a public data source exists. Use web search for facts you cannot find locally. Team size and the deadline normally come from the repo or the course rules; ask only if they are missing.

Fewer than five is better. If the answers leave a gap, do not ask a sixth question. Make a guess and label it (next step).

### 5. Mark every guess, invent nothing

Anything not stated by the student, the repo or a source you looked up is a guess, and a guess is written as `[ASSUMPTION: ...]` right where it appears. This keeps the student honest at the defense: they can see which lines are decisions and which are placeholders to confirm. Never make up facts, user research, market numbers, percentages, timings or counts. If a requirement would need a number you do not have, either leave the number out or write `[ASSUMPTION: ...]`. Cite looked-up facts with where they came from.

### 6. Say what and why, never how

A PRD describes outcomes and reasons. Libraries, frameworks, screens, layouts, database names, endpoints and architecture belong in later documents (design, `CLAUDE.md`, plans), and putting them here would commit the student to choices before they have made them and would make the PRD harder to defend. When a course rule forces a technical fact, such as using an external REST API, write it as a capability ("shows official data from an outside source") and leave the mechanism out.

### 7. Keep version 1 small

Sort requirements into Must have / Should have. Read the team size from the user or the repo, the same way as the deadline (31.1.2027 unless the repo says otherwise), and ask only if it is missing.

Must has two parts. **Course-required Musts** are the items `references/course-rules.md` marks as binding (the Users items and the loading, scroll and offline capabilities). They stay in Must, because the brief says its list is binding and "Our app doesn't need this requirement" is not accepted. Write each one tersely: one EARS line and one AC, with its failure path inside that AC. **App-specific Musts** are everything else: the three threshold rules and the shortest path through the app's story. Keep them to at most 8, because those are the requirements the student has to design and defend. Anything beyond goes to Should have, or to Future improvements.

Things that did not make it go in "Future improvements", each with what would bring it in, instead of disappearing, because the course specification asks for future improvements too. Things the app should never do go in "Never", which protects the student from scope creep later and gives them a ready answer when someone asks "why no likes or comments?".

Do not estimate durations or effort (weeks, hours, sprints). You cannot measure the team's pace, and an invented figure will be challenged at the defense. The sizing is a judgment call: say it as counts, what was cut and why, in a sentence, and mark it as an `[ASSUMPTION]`.

### 8. Write requirements in EARS form

One requirement, one "shall". EARS (Easy Approach to Requirements Syntax) keeps each line testable: the trigger or condition is explicit, and the response is a single observable behavior. The patterns are in `references/prd-template.md`. If a sentence needs "and" between two behaviors, split it into two requirements.

Every requirement gets acceptance criteria that a person can check on a phone, and at least one of them is a failure path (what happens when the network drops, the input is wrong, the user is not signed in, and so on). Failure paths matter because that is where unfinished apps get caught at a defense. Course-required Musts are the exception to the usual two or three criteria: one AC bullet, with the failure path written inside it ("...; Fail: ...").

### 9. Add the course constraints

Include the short "Course constraints" section from the template, drawn from `references/course-rules.md`: the three threshold rules, and the user-management items, written as capabilities. Leave out rules that do not apply (for example the team-of-three extras when the team is smaller) and do not add rules that the course never stated. Check that the idea is not "basically Instagram" and say in one line why it is not. If you think it is, tell the student plainly before drafting more. When you cite a course rule, copy its wording from the "Quote verbatim" block in `references/course-rules.md` and put it in quotation marks. A paraphrase gets no quotation marks, because the student may repeat it to the lecturer. The "Course constraints" section only maps each rule to requirement IDs; it does not repeat them.

### 10. Draft, self-check, hand over

Write `docs/PRD.md` from the template. Count the words (`wc -w` is enough). If it is over about 1,450, cut before handover by shortening wording and dropping Future items; do not drop a required section. Then read `references/rubric.md` and check your own draft against it, fixing what you can. Confirm that the four items the course Moodle specification asks for are present as headings: the goal (with problem and users), functional requirements as Must have / Should have, future improvements, and use cases, and that every Must requirement (C and M) appears in at least one use case. Hand over with a short message: where the file is, how many `[ASSUMPTION]` tags are left for the student to confirm, and the one or two lines most likely to be challenged at the defense. Do not claim the PRD is good; offer validate mode.

## Validate mode

The point of this mode is an independent read of the file as it stands, so it never edits anything. Do not write or modify `docs/PRD.md` or any other file, even to fix an obvious typo; report it instead.

1. Read `docs/PRD.md`. If it is missing, say so and stop.
2. Read `references/rubric.md` and `references/course-rules.md`.
3. Score every criterion with the rubric's scale, quoting the line that justifies each score. A score without evidence from the file cannot be checked.
4. Report: a table of criterion, score and evidence, the total and the verdict, then the three highest-value fixes in order. Say the fixes; do not apply them.
5. Offer to switch to write mode if the student wants the fixes applied.

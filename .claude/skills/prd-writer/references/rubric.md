# PRD rubric

Used by validate mode (read-only) and as a self-check before handing over a draft. Fifteen criteria, each scored 0, 1 or 2, for a total out of 30. Score from what the file actually says, and quote the line that justifies each score. A score with no quoted evidence is not valid.

Scale for every criterion: **2** = clearly met, **1** = partly met or inconsistent, **0** = missing or contradicted.

| # | Criterion | 2 means | 0 means |
| --- | --- | --- | --- |
| 1 | Problem and user | A named primary user, a situation and a reason it hurts, in a few lines | No user, or "everyone" |
| 2 | Goal is provable | Goal stated in a sentence and checkable in a demo | Vague, or only an invented metric |
| 3 | What and why only | No libraries, screens, layouts, database or endpoint names | Several "how" details |
| 4 | Grounded | Every guess tagged `[ASSUMPTION: ...]`; no unsourced numbers or facts; no durations or effort estimates (weeks, hours, sprints) unless the student gave them | Invented figures, durations, research or facts presented as true |
| 5 | Small v1 | Must have / Should have present; at most 8 app-specific Musts; every binding course item is a terse Must | No priorities, more than 8 app-specific Musts, or a binding course item moved to Should |
| 6 | EARS form | Each requirement follows an EARS pattern with exactly one "shall" | Free prose, or several "shall"s per item |
| 7 | Testable criteria | Each requirement has acceptance criteria observable on a phone | Criteria missing or unobservable ("works well") |
| 8 | Failure paths | Every Must and Should has a failure path (inside the single AC for course-required Musts) | Happy path only |
| 9 | Course constraints | Sharing (text + image seen by another user), outside content, not-Instagram, and the user items are present as capabilities and linked to requirements | A threshold rule missing |
| 10 | Defensible and short | About two pages (no more than about 1,450 words), has an assumptions list, nothing the student could not explain | Padded, or reads as written by someone else |
| 11 | Never list | Never names at least two concrete things tied to this idea | Missing or generic ("anything else") |
| 12 | Use cases | 2 to 4 use cases, each with an actor, where it starts, steps, a result and one alternative or failure flow | Missing, or most parts absent |
| 13 | Use-case coverage | Every C and M requirement ID appears in at least one use case (1 = one is missing) | Use cases and requirements are not linked |
| 14 | Future improvements | Each item says what it is and what would bring it in, and none is also a Must or Should (1 = some lack the "what would bring it in") | Missing, or Could-style ideas are left inside the requirements |
| 15 | Always-true rules | Privacy, ownership (only the owner edits or deletes) and no-network behavior are each stated | Any of the three missing |

## Hard fails

These limit the verdict no matter the total, because the brief says a project missing a threshold rule does not pass.

- A threshold rule (sharing, outside content, not Instagram) is absent or contradicted: verdict cannot be above "Needs work".
- Points 8, 9 or 10 are described in the PRD: note it as scope creep, not a fail; ask to remove.
- Rules that the course never stated are presented as course rules: score criterion 9 as 0 and name them.

## Verdict

| Total | Verdict |
| --- | --- |
| 27 to 30 | Ready to defend |
| 21 to 26 | Needs work: fix the listed items |
| 0 to 20 | Rework: one or more basics are missing |

## Report format

1. Table: criterion, score, evidence (quoted line or "absent").
2. Total and verdict, plus any hard fail.
3. The three highest-value fixes, in order, each one sentence. Do not apply them.
4. Count of remaining `[ASSUMPTION]` tags the student still has to confirm.

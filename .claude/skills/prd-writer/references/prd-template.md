# PRD template

Target length: about two pages. Every line should be something the student can explain and demonstrate on a phone. Delete any section line that cannot be filled honestly instead of padding it. Replace the angle-bracket text; keep headings.

The student's name, the date and the version go in the header. Use today's date for the date.

---

```markdown
# PRD: <App name>

<One line: what the app is, for whom.>
Team: <names> · Date: <date> · Version 1 deadline: <31.1.2027 unless the repo says otherwise>

## 1. Goal
**Problem and users.** <Who has the problem, in what situation, and why the current way is painful.
3 to 5 lines. Name one primary user. Anything not from the student or a cited source is an
[ASSUMPTION: ...].>

**Goal.** <The app's main purpose in one or two sentences, and how the student will know it worked,
stated as something observable in a demo, not as an invented metric.>

## 2. Functional requirements

Format: ID, EARS sentence with one "shall", then acceptance criteria (AC). Each requirement has at
least one failure-path AC, marked "Fail:".

### Must have
#### Course-required (binding, keep terse)
**C1.** <EARS, one line>
- AC: Given <state>, when <action>, then <result>; Fail: <bad case and what the user sees>.

(C2, C3 ... one per binding item that applies to this app: sign up, log in, stay signed in, log out,
own posts, edit, delete, profile, loading, scroll, offline.)

#### App-specific (at most 8)
**M1.** <EARS requirement>
- AC: Given <state>, when <action>, then <observable result on the phone>.
- Fail: Given <bad state/input/offline>, when <action>, then <what the user sees and what does not happen>.

(M2, M3 ... the three threshold rules and the shortest path through the story.)

### Should have
**S1.** <EARS requirement> with AC and Fail as above.

## 3. Future improvements
Not part of version 1. Each says what it is and what would bring it in.
- **F1.** <what the improvement is> Brought in when: <the condition, e.g. which Must/Should is done,
  or what the student learns from a demo>.

## 4. Use cases
2 to 4 use cases. Describe the story from the user's point of view, not screens. Name the
requirement IDs each one exercises. Every C and M requirement appears in at least one use case.

**UC1. <Name>** (covers M1, M2 ...)
- Actor: <named or role>
- Starts: <the situation they are in when it begins>
- Steps: <3 to 6 short steps in plain words>
- Result: <what they have or see at the end, the moment they got what they came for>
- Alternative or failure flow: <one: what happens when a step goes wrong or goes differently>

## 5. Never
Things this app will not do, so scope cannot creep, e.g. likes, comments, followers.
- <Concrete thing tied to this idea>

## 6. Always true
- Privacy: <what is never shown to other users>
- Ownership: <only the owner can edit or delete their content>
- No network: <what the user still sees and what they are told>

## 7. Course constraints
Written as capabilities, not technologies. Reference the requirement that satisfies each.
- Sharing: <how one user's text + image becomes visible to another user> (see M?)
- Outside content: <what content comes from an external source and where it shows> (see M?)
- Not Instagram: <one line on why the app is a different kind of thing>
- Users: see C? (sign up, log in, stay signed in, log out, own posts, edit, delete, profile)
- Loading and offline: see C? (loading indicator, more content on scroll, last loaded content without a network)

## 8. Assumptions and open questions
- <Every [ASSUMPTION] from above, restated for confirmation, plus questions only the student can settle.>
```

---

## EARS patterns

EARS (Easy Approach to Requirements Syntax) puts the trigger or condition up front so the requirement can be tested. Name the system by what it is ("The app"), and use one "shall" per requirement.

| Pattern | Form | Use when |
| --- | --- | --- |
| Ubiquitous | The app shall <response>. | Always true. |
| Event-driven | When <trigger>, the app shall <response>. | A user or system event starts it. |
| State-driven | While <state>, the app shall <response>. | It holds as long as a state lasts. |
| Optional feature | Where <feature is present>, the app shall <response>. | Only for a variant. |
| Unwanted behavior | If <bad condition>, then the app shall <response>. | Errors and failure paths. |

Rules of thumb:
- If a sentence has "and" joining two behaviors, split it.
- The response is something a person can see or confirm on a phone, not an internal action.
- "Fast", "easy" and "intuitive" are not testable. Either say what the user sees, or leave the number out. A number the student did not provide is an `[ASSUMPTION: ...]`.
- What and why only. No library, screen, layout or database names.

Example (not from any real app):
- When the user submits a new trail report with a photo, the app shall show the report to other signed-in users.
  - AC: Given I am signed in on phone A, when I submit a trail report with a photo, then it appears on phone B.
  - Fail: Given the photo is missing, when I submit, then the report is not created and I am told what is missing.

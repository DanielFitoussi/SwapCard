# Report template

The whole final message. Keep the order. Write "none" for an empty section, and do not drop it.

```
## Review: <what was reviewed: file, diff or branch>

### R1 · <Blocker | Major | Minor> · <short title>
- Where: <path>:<line>   (also: <path>:<line>, ...)
- Rule: <id: A, DA, D, K, L, U, SL, TC, N, SC or BUG, or "CLAUDE.md Never-N">   (Also: <id>, only if the fix differs)
- Evidence: `<the code quoted>`, <what it does, one clause>
- Fix: <one or two sentences, in words>

### R2 · ...

### Not covered by a rule
- <a problem no id covers that is not a BUG, one line each, or "none">

### Architecture
| Rule | Result | Evidence |
|---|---|---|
| A1 | <pass, fail, n/a or not checked> | <file:line and code; or search, files, nothing found; or R<n>; or why n/a> |
| A2 | | |
| A3 | | |
| A4 | | |
| A5 | | |
| A6 | | |
| A7 | | |
| A8 | | |
| DA1 | | |
| DA2 | | |
| D1 | | |
| D2 | | |
| D3 | | |
| D4 | | |
| D5 | | |
| D6 | | |
| D7 | | |
| D8 | | |
| D9 | | |

### Checked
- <groups with no finding, by ids, for example "U1 to U6, U8 to U13, L1, L3 to L5: no finding">

### Not run
- <each command or check you could not run, with the reason>
- <each source you could not read, for example "no request given: SC3 not checked">

### Verdict: <Approve | Changes requested | Cannot review>
<n> Blocker, <n> Major, <n> Minor. <One sentence of reason.>
```

Findings go most severe first, ids in that order. "Checked" is one line per group, not praise.

The Architecture table is filled when a Kotlin file changed; otherwise write "none: no Kotlin file changed". Its ids are not repeated under Checked.

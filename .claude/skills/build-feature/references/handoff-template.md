# Hand-off report template

Fill in every section, in this order. Write a section as "none" when it is empty. Do not drop it.

```
## Hand-off: <check ids>

**Ran** (commands and checks you ran in this session, with the result you saw)
- <command>: <result, with counts, or the first error line>
- <check id>: <what you saw on the emulator>

**Not run** (each with the reason)
- <emulator or two-phone checks, by id>
- <lint, the test-breaks check, anything skipped or blocked>
- Review subagent, pull request and CI: not part of this skill.

**Gaps and assumptions**
- <each one, or "none">

**Changed files** (every one, marked new or changed)
- <path>

**Files to add** (by name, nothing is committed)
- <path> (one line per file, even if it repeats Changed files)

**For REVIEW_LOG.md**
- <what you got wrong and fixed, or "nothing">
```

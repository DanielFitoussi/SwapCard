# new-screen: benchmark

Run on 25.12.2026 with claude-sonnet-5-6. Each run was `claude -p` in its own throwaway clone, outside the repo. A separate grader agent scored the replies under X/Y labels. The assertions are in `evals.json`.

## Evals 1 and 2 (round 2)

| Eval | With skill | Without | With, round 1 | Time with / without | Tokens with / without | Cost with / without |
|---|---|---|---|---|---|---|
| 1 build-profile-screen | 9/10 | 3/10 | 6/10 | 69 s / 81 s | 610k / 673k | $0.59 / $0.97 |
| 2 add-my-listings | 8/8 | 3/8 | 3/8 | 89 s / 47 s | 615k / 596k | $1.07 / $0.54 |

- Round 1 used the skill without the "The plan names" list, and older assertions, so its scores are not directly comparable.
- The without-skill replies are round 1's, regraded. The Profile reply scored 4/10 in round 1 and 3/10 in round 2.
- Eval 3 (fix-is-not-a-new-screen) ran in round 1 only: 3/3 with and without the skill.

## Held-out check: eval 4, edit-listing

| With skill | Without | Time with / without | Tokens with / without | Cost with / without |
|---|---|---|---|---|
| 8/10 | 3/10 | 106 s / 79 s | 699k / 573k | $1.02 / $0.88 |

## The two failures with the skill on eval 4

1. **No Loading case.** The plan added `Loading`, which SCR8 marks "cannot occur".
2. **Each new string.** The plan wrote "the four SCR8 messages, word for word" and did not list them.

The one failure with the skill on eval 1: Offline has a row in the state table but no UiState case.

## Limits

- One run per cell.
- Held-out means no run had seen eval 4's assertions. They were written from the same "The plan names" list the skill contains, so they show that the list is followed, not that the plan is good beyond it.
- The blinding was incomplete: `tool-calls.txt` showed the grader which runs used `new-screen`, in both rounds.
- A second leak: the skill files were copied in with no commit, and some with-skill replies mentioned the uncommitted files, which also showed the grader which arm wrote them.
- The runs measured `SKILL.md` before the R2, A7 and SL7 edits of the review.
- Profile assertion 1 and Edit assertion 2 were judged strictly: the first allows no deferred Offline state, and the second fails a Loading case even when the plan raises the gap and asks.

## Open for the Edit listing step

Two spec conflicts, to settle before SCR8 is built:

1. **Loading.** `docs/ux/EXPERIENCE.md` says SCR8 cannot be loading. The `EditListing` key in `docs/navigation.md` carries only `listingId`, so the screen has to fetch the listing.
2. **Where Save goes.** `docs/ux/EXPERIENCE.md` says SCR7. `docs/navigation.md` move 25 says back to the screen that opened Edit (SCR4 or SCR7).

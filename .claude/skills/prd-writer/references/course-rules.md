# Course rules (from llms.txt)

Source: `llms.txt`, "Final Project Brief", Mobile Application Development (681180), Colman College, 2026-27 Fall. Copied here so the skill works when `llms.txt` is not at hand. If `llms.txt` exists and differs, the brief wins. Do not add rules that are not listed here.

## Threshold requirements

"A project that misses one of these does not pass":

1. **Sharing:** one user uploads content (text + image) and another user can see it.
2. **External REST API:** the app shows content from an external REST API.
3. **Not Instagram**, and not an app that is basically Instagram.

Also in the brief: "This list is binding for everyone. 'Our app doesn't need this requirement' is not accepted."

## Quote verbatim

When citing a rule, copy it with its quotation marks. Do not paraphrase inside quotation marks.
- "Sharing: one user uploads content (text + image) and another user can see it."
- "External REST API: the app shows content from an external REST API."
- "Not Instagram, and not an app that is basically Instagram."
- "A project that misses one of these does not pass"
- "This list is binding for everyone."

## Point 6, Users (the user items, to be written as capabilities)

- Sign up and log in.
- A screen with the posts the user uploaded.
- Edit a post (text and image) and delete a post.
- Once logged in, the next launch recognizes the user without logging in again.
- Log out.
- A profile with the user's picture and name, and editing both. Deleting a user is not required.

(The brief names the sign-in technology. In the PRD write only the capability, not the technology.)

These Users items, and the loading, scroll and offline capabilities below, are binding. The PRD writes them as course-required Musts (terse, IDs C1, C2 ...), never as Should.

## Observable behavior from points 4 and 5 (write as capabilities)

- **Loading indicator.** Brief point 4: "network and database work is asynchronous, with loading indicators in the right places." Capability: while content loads, the user sees that it is loading.
- **Content keeps loading as the user scrolls.** Brief point 5: "incremental loading". Capability: when the user scrolls toward the end of the content, more of it loads.
- **Last loaded content visible without a network.** Brief point 5: "a cache of both objects and images in a local Room database. Firebase's own offline features are not your local store." Capability: with no network, the content loaded earlier, images included, is still shown.

The brief does not literally say "visible without a network". That capability is an inference from the cache requirement, agreed with the student. Asynchronous work, Room and Coil are how, so they stay out of the PRD.

## Stage 1 deliverables ("Project definition", due before L6)

- The app's goal (its main purpose).
- Its functional requirements, prioritized as must have / should have, with future improvements.
- The repo is open, with `SPEC.md`, a first `CLAUDE.md` and `docs/standards.md`.

The PRD covers the first two bullets. The repo files are separate work.

The course Moodle submission box lists use cases as part of the specification, so the PRD includes them even though the brief lists them under Stage 2.

## Scope by team size

"The scope must match the team size." Teams of 3 or more must also add a map of all shared content, content linked to a location, device location from GPS, and a details screen opened from the map. These apply only to teams of 3 or more (the brief sets teams at 2-4, so a solo student needs the lecturer's approval). Read the team size from the user or the repo before deciding.

## Defense facts that shape the PRD

- There is no second date: the app is presented and checked, with no fixing and resubmitting.
- Every team member must be able to explain any part without the agent.
- The student walks through one feature's lifecycle, starting from its spec item, so each requirement in the PRD should be provable and small enough to be traced to one.

## Out of the PRD's scope

Points 8, 9 and 10 (Material Design 3, the agentic lifecycle, skills and standards) describe how the app is built, not what the product is. Leave them out of the PRD.

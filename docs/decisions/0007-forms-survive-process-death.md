# 0007 · A half-filled listing survives the app being killed

## Context
A seller may leave the app to copy something, and Android may kill it. The create-listing draft is in memory only.

## Decision
The Create listing ViewModel keeps the typed text, condition, switch, photo reference and the chosen card's id and version in `SavedStateHandle`, and restores the draft from them. The Edit listing ViewModel follows the same rule for its typed fields. Pick card (SCR6) follows it too, for the typed text, the card id and the version.

## Price
- Restore code and tests.
- The picked photo must be copied into an app file, because access to the picker's reference may not outlive the process.
- The card's name and image are fetched from TCGdex again after a restore.

## So do not
- Do not keep form input only in a ViewModel field or in the draft.
- No images or whole lists in `SavedStateHandle`.
- No saved drafts in Room; the spec does not ask for them.

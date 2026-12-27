# 0006 · A message to the user is state

## Context
A one-time event is lost if nobody is collecting, for example during a rotation. navigation.md planned one for "Listing published".

## Decision
Every message is a value in the UiState. When it is cleared depends on its kind:
- A one-time message ("Listing published.", delete failed, mark as sold failed) is held until the screen reports it as shown. For "Published" the repository holds "just published", and the ViewModel puts it in its UiState.
- A form error stays until the user submits again. Two are also cleared by the fix: "The name cannot be empty" when the user types in the name (Profile), and "Choose a card and a version to publish." when a card is chosen (Create listing). Typing does not clear the others.

## Price
- One more event per one-time message, to clear it.
- "Just published" is in memory, so it is gone if the app is killed.

## So do not
- No `SharedFlow` or `Channel` carrying messages to a screen.
- Do not navigate on the line after a delete is requested; leave when the state says it happened.

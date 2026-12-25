# 0006 · A message to the user is state

## Context
A one-time event is lost if nobody is collecting, for example during a rotation. navigation.md planned one for "Listing published".

## Decision
"Published" and every failure message are values held until the screen reports them as shown: the repository holds "just published", and the ViewModel puts it in its UiState.

## Price
- One more event per message, to clear it.
- "Just published" is in memory, so it is gone if the app is killed.

## So do not
- No `SharedFlow` or `Channel` carrying messages to a screen.
- Do not navigate on the line after a delete is requested; leave when the state says it happened.

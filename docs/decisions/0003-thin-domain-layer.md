# 0003 · A thin domain layer for shared rules

## Context
Delete and mark as sold are offered on two screens, and publish and edit share their field rules. A rule written in a screen or ViewModel gets copied. We chose this over Layers, the rung the lecture calls the minimum (slide 48), because SwapCard has rules shared between screens, which is when that slide says Clean is worth its price.

## Decision
`domain/` holds the models, the repository interfaces and a use case only for a real rule or one two screens share: publish, edit, delete, mark as sold, view listing, log in, sign up, save profile.

## Price
- More files, and an interface with a single implementation.
- Readers must know that some actions have a use case and others do not.

## So do not
- No use case that only forwards a call to a repository.
- No owner, sold or field rule in a composable or ViewModel. Hiding a button is not the rule.
- No Android, Firebase, Room or Ktor import in `domain/`.

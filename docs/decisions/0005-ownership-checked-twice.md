# 0005 · Ownership is checked in the app and on the server

## Context
The app talks to Firestore with no server of ours in between, so a modified client can skip any check that exists only in the app.

## Decision
Use cases decide who may change a listing, and Firestore security rules, kept in the repository, enforce it again.

## Price
- The rule is written twice, in two languages, and the two can drift.
- The rules need their own check; Kotlin unit tests do not cover them.

## So do not
- No new write to Firestore without a matching security rule.
- No read of listings or profiles without a signed-in user (M1).
- No rules changed only in the Firebase console.

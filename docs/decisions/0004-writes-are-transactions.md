# 0004 · Listing changes are Firestore transactions (provisional)

Status: **provisional**. Firestore is taught in lecture 9; review this then.

## Context
Publish, edit, delete and mark as sold must be refused with no network (M4.5, C6.2, C7.2, S1.3). An ordinary Firestore write is queued and sent later.

## Decision
Each listing change is a Firestore transaction, which fails when offline, and Room is updated only after it succeeds.

## Price
- Every change is written as a transaction, even a single one.
- The screen waits for the server before it shows the change.

## So do not
- No plain `set`, `update` or `delete` on a listing document.
- No Room update before the transaction succeeds.
- No outbox or "send later".
- Do not rely on a connectivity check alone.

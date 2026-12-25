# 0001 · Firestore for data, Cloudinary for photos

## Context
A listing posted on one phone must appear on another (T5.1). SPEC.md named only Firebase Authentication. Firebase Storage needs a card on file.

## Decision
Listings and seller profiles live in Firestore with offline persistence off, photos go to Cloudinary with an unsigned upload preset (recommended in lecture 2), and Firebase Auth holds the users.

## Price
- Two services to set up instead of one.
- The preset can be read out of the app, so anyone can upload to the account.
- The app cannot delete a photo without a secret, so photos of deleted or edited listings stay on Cloudinary, reachable by their URL.
- A photo uploaded before a failed publish is left unused.

## So do not
- No Cloudinary API secret or signed upload in the app.
- No Firebase Storage.
- Do not turn Firestore offline persistence on.
- No email address or password in a Firestore profile (M7.3).

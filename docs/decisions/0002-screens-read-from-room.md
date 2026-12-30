# 0002 · Screens read listings only from Room

## Context
Listings are in Firestore, must show with no network (C11), and two read paths per screen can disagree.

## Decision
Feed, My listings and Listing details observe Room, and the repository fetches from Firestore and writes what it gets into Room.

## Price
- We write the sync ourselves, including removing listings deleted elsewhere and marking those sold elsewhere as sold (decision [0010](0010-refresh-from-a-bookmark.md)).
- Room holds only what has been fetched.

## So do not
- No screen or ViewModel shows a Firestore result directly.
- No Firestore snapshot listener in the UI.
- Search and filter go through the repository, and their results reach the screen from Room.
- A fetch that must report "no network" asks the server, not Firestore's memory cache.

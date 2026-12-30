# 0011 · Log out empties Room and the bookmarks

## Context
No listing may show after log out (M1.2), and the next user on this phone may be someone else. A bookmark left from another user would hide listings from the new one.

## Decision
Log out and session ended (C3.2) clear the DataStore values first, then empty both Room tables.

A list with no bookmark shows no saved rows, and its first load replaces that list's rows: one Room transaction deletes them (Feed: listings of other users; My listings: the user's own) and saves the new ones. So a log out or a first load that stopped halfway leaves nothing the next user can see.

Android backup is off in the manifest, and `data_extraction_rules.xml` leaves all app data out of a transfer to another phone (step 4.2).

Emptying Room at log out starts in stage 5, decided by Daniel on 30.12.2026 (step 4.2): without a server, emptying Room would destroy the listings. Until then log out keeps the rows, and the session hides them.

## Price
- The next login loads everything again and needs the network.

## So do not
- Do not keep a table or a bookmark from one user to the next.
- Do not empty Room before the DataStore values: a bookmark with no rows would hide older listings.
- Do not save a server answer that arrives after log out.

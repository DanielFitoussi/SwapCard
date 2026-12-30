# 0011 · Log out empties Room and the bookmarks

## Context
No listing may show after log out (M1.2), and the next user on this phone may be someone else. A bookmark left from another user would hide listings from the new one.

## Decision
Log out and session ended (C3.2) clear the DataStore values first, then empty both Room tables.

A list with no bookmark shows no saved rows, and its first load replaces that list's rows: one Room transaction deletes them (Feed: listings of other users; My listings: the user's own) and saves the new ones. So a log out or a first load that stopped halfway leaves nothing the next user can see.

Android backup is still on; step 4.2 turns it off in the manifest.

## Price
- The next login loads everything again and needs the network.

## So do not
- Do not keep a table or a bookmark from one user to the next.
- Do not empty Room before the DataStore values: a bookmark with no rows would hide older listings.
- Do not save a server answer that arrives after log out.

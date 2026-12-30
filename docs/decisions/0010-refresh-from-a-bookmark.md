# 0010 · Lists refresh from a bookmark

Status: the phone side is decided. The Firestore half is **open** until lecture 9.

## Context
Room must learn about listings changed, sold or deleted on other phones without loading everything again.

## Decision
- Opening a list asks for what changed since its bookmark. The Feed and My listings have one each, because the Feed loads only the newest listings and My listings loads all of the user's own.
- The bookmarks, and how far the Feed was scrolled (`feedOldestLoaded`), are Preferences DataStore values (lecture 8, slides 43 and 46). A missing bookmark means the list was never loaded.
- The rows are saved first, in one Room transaction, and then the bookmark or `feedOldestLoaded` moves. If the app dies in between, the same changes are asked for again.
- A removed listing is deleted from Room (lecture 8, slide 48). A sold one stays, marked as sold.
- The last change that reached the server wins.

## Price
- A request each time a list opens.
- Room and DataStore cannot change in one transaction, so the order matters, and some changes may be fetched twice.
- A removed listing stays on the server as a mark.
- Another user's sold listings stay in Room, unseen, until log out.
- When two phones edit the same listing, the first edit is lost without a message.

## So do not
- Do not move a bookmark before its rows are saved, or outside loading or refreshing its list.
- Do not show Feed rows older than `feedOldestLoaded`.
- Do not really delete a listing on the server; mark it as removed.

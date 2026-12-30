# PRD: SwapCard

A Pokemon card marketplace for collectors.
Team: Daniel Fitoussi (solo) · Date: 16.12.2026 · Version 1 deadline: 31.1.2027

## 1. Goal
**Problem and users.** The primary user is a Pokemon card collector who wants to sell a card they do not need, often to get another card, or offer it for a swap. Today this happens in general chat groups and social feeds: listings get buried, buyers cannot tell which card or version it is, and nobody knows if the price is fair [ASSUMPTION: not checked with users]. Second user: a collector seeking a specific card at a fair price.

**Goal.** SwapCard gives Pokemon card trading a dedicated place. It works if a seller posts a card on one phone and a buyer on another sees the exact card and version, both prices and how to reach the seller.

## 2. Functional requirements
"Card source" means TCGdex.

### Must have
#### Course-required
**C1.** When a new user signs up, the app shall create their account.
- AC: Valid details sign me in; Fail: invalid or used details show a message.

**C2.** When a registered user logs in, the app shall open their account.
- AC: Correct details show the listings; Fail: wrong details or no network show a message.

**C3.** While a user is logged in, the app shall recognize them at the next launch.
- AC: Reopening does not ask me to log in; Fail: if my saved session is no longer valid, I am asked to log in again.

**C4.** When a user logs out, the app shall end their session.
- AC: I am asked to log in, and going back shows no listing; Fail: with no network, I am still logged out.

**C5.** The app shall show each user the listings they posted.
- AC: My listings show only mine; Fail: with none, I am told so.

**C6.** When the owner edits a listing, the app shall save the new text and photo.
- AC: Another phone shows the changes; Fail: offline or incomplete, the old listing stays, with a message.

**C7.** When the owner deletes a listing, the app shall remove it for all users.
- AC: Once confirmed, it disappears everywhere; Fail: offline, it stays, with a message.

**C8.** The app shall let each user edit their profile picture and name.
- AC: Changes remain after reopening; Fail: an empty name or failed save keeps old values.

**C9.** While content is loading, the app shall show a loading indication.
- AC: On a slow network I see it; Fail: if loading fails, I see a message and a retry.

**C10.** When the user scrolls near the end of the listings, the app shall load more.
- AC: Older listings appear; Fail: shown ones stay and I can retry.

**C11.** While there is no network, the app shall show previously loaded listings with images.
- AC: In airplane mode they are still shown; Fail: with none loaded, I am told so.

#### App-specific
**M1.** If a user is not logged in, then the app shall block access to listings.
- AC: Opening the app asks me to log in or sign up.
- Fail: Logged out with no network, I see no listing, not even one loaded earlier.

**M2.** When a seller creates a listing, the app shall require an English card picked from the card source.
- AC: The picked card's official name, set and image (if the card source has one) are on my listing.
- Fail: With no match, I am told so; I cannot type a card in.

**M3.** When a seller picks a card, the app shall require a version from those the card source lists for it (for example normal, holo, reverse).
- AC: A card listed without holo does not offer holo.
- Fail: With no version chosen, publishing asks for one.

**M4.** When a seller publishes, the app shall create a listing with their photo, condition, price in USD, description and free-text contact details.
- AC: With all filled and a condition of Near Mint, Lightly Played, Moderately Played, Heavily Played or Damaged, it appears in my listings.
- Fail: A missing field, a price not above zero or no network publishes nothing; I am told why; input stays.

**M5.** If the card source is unreachable while posting, then the app shall block publishing until a retry succeeds.
- AC: Once it is back, retry publishes without retyping.
- Fail: While down, publishing stays blocked; input is kept.

**M6.** When a listing is published, the app shall show it to other logged-in users.
- AC: A publishes; B sees A's photo and text, newest first.
- Fail: If B has no network, refreshing keeps earlier listings and says so.

**M7.** When a buyer opens a listing, the app shall show all its details.
- AC: I see card, version, the seller's photo, the official image if the card source has one, condition, price, description and contact details.
- Fail: If it was deleted meanwhile, I am told it is unavailable.

**M8.** When listing details are shown, the app shall show the TCGplayer market price in USD for that version beside the asking price.
- AC: I see both prices.
- Fail: With no TCGplayer price, "no market price"; with the source unreachable, "market price unavailable".
- Note: one checked card (swsh3-136) returned TCGplayer USD prices by version; a card without a price uses the Fail path.

### Should have
**S1.** When the owner marks a listing as sold, the app shall remove it from other users' listings.
- AC: My listings show it as sold.
- Fail: With no network, it stays unsold, with a message.

**S2.** When a seller saves "open to trade" as set or cleared while posting or editing, the app shall show buyers that choice.
- AC: I set it while posting and another phone shows "open to trade"; I clear it by editing and the mark disappears.
- Fail: If I change it with no network, buyers still see the old value and I am told it was not saved.

**S3.** When a buyer searches a card name, the app shall show only matching listings.
- AC: Only that card's listings show.
- Fail: With no match, I am told there are no results.

**S4.** When a buyer filters by condition, the app shall show only listings in that condition.
- AC: Choosing Near Mint shows only Near Mint.
- Fail: With none, I am told so and can clear the filter.

## 3. Future improvements
All are brought in when every Must and Should works.

- **F1.** In-app chat.
- **F2.** Full trading with swap offers.
- **F3.** WhatsApp or call buttons.
- **F4.** Browsing without an account.
- **F5.** Cards in other languages.

## 4. Use cases
**UC1. Join** (C1, C2, C3, C4, C8, M1)
- Actor: a new collector with no account.
- Starts: they have the app and want to see or post cards.
- Steps: sign up; set profile; reopen; log out, log in.
- Result: an account only they use.
- Failure: wrong details keep them out.

**UC2. Sell or offer a card** (M2, M3, M4, M5, M6)
- Actor: a seller with a card to sell or swap.
- Starts: they have a card they no longer need.
- Steps: pick card and version; add photo and details; publish.
- Result: collectors see the exact card for sale.
- Failure: the card source is down; they retry with nothing lost.

**UC3. Find a card** (C9, C10, C11, M7, M8)
- Actor: a buyer wanting a specific card.
- Starts: they are missing a card and want a fair price.
- Steps: browse; scroll for more; open a listing; compare prices; contact the seller outside the app.
- Result: a contact, with the card and price known.
- Failure: with no network, earlier listings still show.

**UC4. Manage my listings** (C5, C6, C7)
- Actor: a seller whose listing needs a change.
- Starts: a listing is out of date or no longer offered.
- Steps: open my listings; edit or delete.
- Result: buyers see only what is current.
- Failure: with no network, the change is refused.

## 5. Never
- Likes, comments or followers.
- Listings without an official card.
- Payments or shipping in the app.

## 6. Always true
- Privacy: passwords and log-in emails stay hidden; contact details need log-in.
- Ownership: only the owner can edit, delete or mark a listing as sold.
- No network: see C11; listing changes are refused, log-out still works.

## 7. Course constraints
- "Sharing: one user uploads content (text + image) and another user can see it." (M4, M6)
- "External REST API: the app shows content from an external REST API." (M2, M8)
- "Not Instagram, and not an app that is basically Instagram." Posts are priced cards, not photos to like.
- Users: C1 to C8. Loading and offline: C9 to C11.

## 8. Assumptions and open questions
Decisions:
- All M4 fields are required; the price is above zero.
- Newest listings come first.
- "No market price" and "market price unavailable" are separate messages.
- Sold cannot be undone.
- Editing cannot change the card or version.
- Deals (payments, shipping) stay outside the app.
- TCGdex is named on purpose: a product decision, as the source of card data and market prices.

Open:
- [ASSUMPTION: not checked with users] The problem described in section 1.
- [ASSUMPTION] This fits one person by the deadline; if not, Should items are cut first.

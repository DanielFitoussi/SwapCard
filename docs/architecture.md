# SwapCard: architecture

Status: in progress (2026-12-30). Cards come from TCGdex, through CardRepositoryImpl. Listings and profiles are in Room, through ListingRepositoryImpl and ProfileRepositoryImpl, with no server behind them yet; a new database starts with sample listings (`data/local/SampleData.kt`) until Firestore. Official card images are loaded and cached by Coil, with one ImageLoader from the Metro graph; the Feed, My listings, Pick card and Listing details show them. Accounts and the session are still in memory. The app has the theme, the navigation shell, the Feed slice (domain, data from Room, Metro graph, FeedViewModel), the My listings screen (list, loading, empty and load error), the Profile screen (name editing and log out), the Listing details screen (delete and mark as sold, for the in-memory session's user, with the official card image; no seller's photo or picture, market price or offline), the Edit listing screen (text, price, condition and open to trade; no photo, and no real network to lose) and the Pick card screen (search, loading more and version choice in a bottom sheet, with the cards of TCGdex and their images) and the Create listing screen (publish with its messages and "Listing published." on My listings; it asks TCGdex for the card's versions before publishing, and for the card itself when it restores a chosen card; the listing is saved in Room; no photo) and the Log in and Sign up screens, with accounts and the session in memory. Create listing has no photo until stages 5.3 and 5.6, so the photo part of M4.1 and M4.3 is not met. The rest here is still planned.

Not built in Account, all left to step 5.1: Checking session (C3.1), Session ended (C3.2) and Offline on launch (M1.2). Accounts and the session are lost with the process, so C3.1 cannot pass. After process death the user is logged out, so the restore of Create listing, Pick card and Edit listing cannot be seen on a phone: check the restore again in step 5.1.

Until stage 5, log out does not empty Room (decision 0011): there is no server to load the listings from again, so the session only hides them. A signed-up account is lost with the process, but its listings and profile stay in Room with no owner; clear the app's data before step 5.1.

The reasons are in [decisions/](decisions/). Keys, stacks and back rules are in [navigation.md](navigation.md).

## Layers
MVVM and UDF. Dependencies point inward: UI → `domain/` ← `data/`.

| Package | Holds | May import | Never imports |
|---|---|---|---|
| Feature packages (`feed/`, `mylistings/` ...): screens | Stateless composables | Compose, Material 3, Coil, `ui/`, `listingform/`, `listingtext/`, their own UiState, `domain/` models | `data/`, `di/`, Firebase, Room, DataStore, Ktor |
| Feature packages: ViewModels and UiState | One UiState per screen, one way in for events | `domain/`, `loading/` (ViewModels only), lifecycle ViewModel, coroutines, Metro annotations, `navigation/` keys | Compose, `Context`, `View`, `data/`, `di/`, Firebase, Room, DataStore, Ktor |
| `loading/` | The load and Retry logic the ViewModels share; only ViewModels and `di/` import it | Kotlin, coroutines, `java.io` | Android, AndroidX (so Compose), Firebase, Room, DataStore, Ktor, any other package of the app |
| `domain/` | Models, repository interfaces, use cases, shared rules | Kotlin, coroutines `Flow`, `java.time`, Metro annotations | Android, AndroidX, Firebase, Room, DataStore, Ktor, `data/`, `di/`, any UI package |
| `data/` | Repository implementations, Room, DataStore, Firestore, Firebase Auth, Ktor | `domain/`, Room, DataStore, Ktor, Firebase, Metro annotations | Any UI package, `navigation/`, Compose |
| `di/` | The Metro graph | Anything it has to connect | nothing is forbidden |
| `navigation/` | Keys, back stacks, `NavDisplay` | Navigation 3, feature packages, `ui/` | `data/` |
| `ui/` | Theme, shared composables (the official card image too) and the placing of a message by its field (`Notice`, `NoticedField`) | Compose, Material 3, Coil | `domain/`, `data/`, `listingform/`, `listingtext/`, feature packages |
| `listingform/` | The listing form fields that Create listing and Edit listing share; only screens import it | Compose, Material 3, `domain/`, `listingtext/`, `ui/`, the string ids (`R`) | `data/`, `di/`, `navigation/`, `loading/`, feature packages, Firebase, Room, DataStore, Ktor |
| `listingtext/` | The words for a listing's values and the text lines that show them, shared by screens | Compose, Material 3, `domain/`, `ui/`, the string ids (`R`), AndroidX annotations | `data/`, `di/`, `navigation/`, `listingform/`, feature packages, Firebase, Room, DataStore, Ktor |

Room entities and Firestore documents stay in `data/` and are mapped to `domain/` models.

## Data
| What | Remote | On the phone | Read by screens from |
|---|---|---|---|
| Listings | Firestore | Room | Room |
| Seller name and picture | Firestore | Room | Room |
| Photos and card images | Cloudinary and TCGdex; Firestore holds the URL | the URL in Room, the picture in Coil's disk cache | Coil loads them |
| Bookmarks and how far the Feed was loaded | not stored | Preferences DataStore | no screen: the listing repository |
| Account and session | Firebase Auth | Firebase Auth | the session repository |
| Card search, versions and market price | TCGdex | not stored | the card repository |
| List of card sets | TCGdex | in memory, loaded when Pick card opens and kept until the app process ends | the card repository |
| Card chosen for a new listing | not stored | in memory | the chosen card store |

Firestore offline persistence is off. A listing carries its card's id, name, set, version and image URL, so showing its text needs no TCGdex call. Tables, refresh and conflicts: [SPEC.md, Data model](../SPEC.md#data-model).

## Who decides what
| Use case | Called by | Rule |
|---|---|---|
| Log in | Log in | Email and password filled; the email is trimmed |
| Sign up | Sign up | Name filled, a valid email, a password of at least 6; name and email are trimmed |
| Publish listing | Create listing | Card and version chosen, every field filled, price above zero, card source reachable |
| Edit listing | Edit listing | Owner, not sold, same field rules as publish (written once) |
| View listing | Listing details | A deleted listing, or a sold one of another user, is unavailable; which of Edit, Mark as sold and Delete the user gets |
| Delete listing | My listings, Listing details | Owner |
| Mark as sold | My listings, Listing details | Owner, not already sold |
| Save profile | Profile | The name is trimmed and must not be blank |

Everything else goes from the ViewModel straight to a repository interface.

## The path of one tap: "Mark as sold" on My listings
1. The user confirms the dialog. The screen sends one event with the listing id and decides nothing.
2. The My listings ViewModel starts a coroutine and calls the mark-as-sold use case.
3. The use case checks: is this the signed-in user's listing, and is it still unsold?
4. The listing repository runs a Firestore transaction. Security rules check the owner again.
5. Only after the transaction succeeds, the repository updates the listing in Room.
6. Room's flow emits. My listings shows Sold, Listing details shows Sold, and the Feed's query leaves the listing out.
7. On a refusal or no network, Room is not touched. The result goes into the UiState, the screen shows the message and reports it as shown.

## Layers at a glance
Arrows are imports. Every arrow that touches `domain/` points into it, and nothing in `domain/` points out.

```mermaid
flowchart LR
  Screens[Screens] --> ViewModels[ViewModels]
  ViewModels --> UseCases[domain use cases]
  ViewModels --> Interfaces[domain repository interfaces]
  UseCases --> Interfaces
  Impl[data implementations] -. implements .-> Interfaces
  Impl --> Sources[data sources]
```

## Graph
Solid arrow: uses. Dotted arrow: implements. The screens, ViewModels, use cases and repository interfaces exist, and so do InMemoryChosenCardStore, CardRepositoryImpl with TCGdex via Ktor, and ListingRepositoryImpl and ProfileRepositoryImpl with Room. InMemorySessionRepository stands in for SessionRepositoryImpl; until step 5.1 it also saves the name from Sign up in Room, an arrow the graph leaves out. SessionRepositoryImpl, the other data sources and the arrows to them are **planned**. So are four arrows that no code has yet: from MyListingsViewModel to DeleteListingUseCase and MarkAsSoldUseCase, and from ListingDetailsViewModel to ProfileRepository and CardRepository.

```mermaid
flowchart LR
  subgraph S["Screens"]
    SLogin[Login]
    SSignUp[SignUp]
    SFeed[Feed]
    SDetails[ListingDetails]
    SCreate[CreateListing]
    SPick[PickCard]
    SMine[MyListings]
    SEdit[EditListing]
    SProfile[Profile]
  end

  subgraph V["ViewModels"]
    VLogin[LoginViewModel]
    VSignUp[SignUpViewModel]
    VFeed[FeedViewModel]
    VDetails[ListingDetailsViewModel]
    VCreate[CreateListingViewModel]
    VPick[PickCardViewModel]
    VMine[MyListingsViewModel]
    VEdit[EditListingViewModel]
    VProfile[ProfileViewModel]
    VSession[SessionViewModel]
  end

  subgraph U["domain: use cases"]
    UPublish[PublishListingUseCase]
    UEdit[EditListingUseCase]
    UDelete[DeleteListingUseCase]
    USold[MarkAsSoldUseCase]
    USaveProfile[SaveProfileUseCase]
    UView[ViewListingUseCase]
    ULogin[LogInUseCase]
    USignUp[SignUpUseCase]
  end

  subgraph I["domain: repository interfaces"]
    IListing[ListingRepository]
    IProfile[ProfileRepository]
    ISession[SessionRepository]
    ICard[CardRepository]
    IChosen[ChosenCardStore]
  end

  subgraph R["data: implementations (planned: SessionRepositoryImpl)"]
    RListing[ListingRepositoryImpl]
    RProfile[ProfileRepositoryImpl]
    RSession[SessionRepositoryImpl]
    RCard[CardRepositoryImpl]
    RChosen[InMemoryChosenCardStore]
  end

  subgraph D["Data sources (planned, except TCGdex and Room)"]
    Room[(Room)]
    DataStore[(Preferences DataStore)]
    Firestore[(Firestore)]
    Auth[Firebase Auth]
    Cloudinary[Cloudinary via Ktor]
    TCGdex[TCGdex via Ktor]
  end

  SLogin --> VLogin
  SSignUp --> VSignUp
  SFeed --> VFeed
  SDetails --> VDetails
  SCreate --> VCreate
  SPick --> VPick
  SMine --> VMine
  SEdit --> VEdit
  SProfile --> VProfile

  VLogin --> ULogin
  VLogin --> ISession
  VSignUp --> USignUp
  VSession --> ISession
  ULogin --> ISession
  USignUp --> ISession
  VFeed --> IListing
  VDetails --> UView
  VDetails --> IProfile
  VDetails --> ICard
  VDetails --> UDelete
  VDetails --> USold
  VCreate --> ICard
  VCreate --> UPublish
  VPick --> ICard
  VPick --> IChosen
  VCreate --> IChosen
  VMine --> IListing
  VMine --> UDelete
  VMine --> USold
  VEdit --> UView
  VEdit --> UEdit
  VProfile --> IProfile
  VProfile --> ISession
  VProfile --> USaveProfile
  USaveProfile --> IProfile

  UPublish --> IListing
  UPublish --> ICard
  UPublish --> ISession
  UPublish --> IProfile
  UEdit --> IListing
  UEdit --> ISession
  UView --> IListing
  UView --> ISession
  UDelete --> IListing
  UDelete --> ISession
  USold --> IListing
  USold --> ISession

  RListing -.-> IListing
  RProfile -.-> IProfile
  RSession -.-> ISession
  RCard -.-> ICard
  RChosen -.-> IChosen

  RListing --> ISession
  RProfile --> ISession
  RListing --> Room
  RListing --> DataStore
  RListing --> Firestore
  RListing --> Cloudinary
  RProfile --> Room
  RProfile --> Firestore
  RProfile --> Cloudinary
  RSession --> Auth
  RCard --> TCGdex
```

## Open questions
1. **Search and filter (S3, S4).** Decide after lecture 9. Either way, screens read only from Room and search goes through the listing repository.
   - Option 1: online, the repository queries Firestore for matches and writes them into Room; offline it covers saved listings only. Price: extra queries and Firestore indexes.
   - Option 2: a Room query over the loaded listings only. Price: an older match is missed until it has been scrolled to, so "no results" can be wrong.
2. **Listings removed elsewhere.** The phone side is answered: decision [0010](decisions/0010-refresh-from-a-bookmark.md). The Firestore half waits for lecture 9.
3. **Cache at log out.** Answered: Room and the bookmarks are emptied, from stage 5 on, decision [0011](decisions/0011-log-out-empties-the-phone.md).
4. SPEC.md open question 2 (how to trigger C3.2 and M5) is still open.
5. **How photos are cached.** Answered: the address in Room, the picture in Coil's disk cache, decision [0009](decisions/0009-picture-addresses-in-room.md).

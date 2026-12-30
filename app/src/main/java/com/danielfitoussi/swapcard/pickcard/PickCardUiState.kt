package com.danielfitoussi.swapcard.pickcard

import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardVersion

sealed interface PickCardUiState {
    // choice is the sheet over the results; null when it is closed.
    data class Search(
        val query: String = "",
        val results: SearchResults = SearchResults.Empty,
        val choice: VersionChoice? = null
    ) : PickCardUiState

    // The card was chosen; the screen leaves.
    data object Used : PickCardUiState
}

// The tapped card, and what the card source answered about its versions.
data class VersionChoice(val card: Card, val versions: Versions)

sealed interface SearchResults {
    // Nothing searched yet.
    data object Empty : SearchResults
    data object Searching : SearchResults
    data class Found(val cards: List<Card>, val more: MoreResults = MoreResults.Idle) : SearchResults
    data object NoMatch : SearchResults
    data object Unreachable : SearchResults
    data object Offline : SearchResults
}

// What happens under the shown results. Idle: there are more, and scrolling near the end loads them.
enum class MoreResults { Idle, Loading, Failed, End }

// The versions of the tapped card.
sealed interface Versions {
    data object Loading : Versions
    data class Offered(val versions: List<CardVersion>, val chosen: CardVersion? = null) : Versions
    data object Unreachable : Versions
    data object Offline : Versions
}

sealed interface PickCardEvent {
    data class QueryChanged(val query: String) : PickCardEvent

    // The keyboard's search key, and Retry: search now.
    data object Search : PickCardEvent

    // The user scrolled near the end of the results, or tapped Retry under them.
    data object LoadMore : PickCardEvent
    data class CardTapped(val card: Card) : PickCardEvent
    data class VersionChosen(val version: CardVersion) : PickCardEvent
    data object UseCard : PickCardEvent
    data object CloseVersions : PickCardEvent
    data object RetryVersions : PickCardEvent
}

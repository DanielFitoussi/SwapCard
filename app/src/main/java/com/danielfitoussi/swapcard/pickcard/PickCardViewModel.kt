package com.danielfitoussi.swapcard.pickcard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardRepository
import com.danielfitoussi.swapcard.domain.CardSourceUnreachableException
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.ChosenCardStore
import com.danielfitoussi.swapcard.domain.FIRST_PAGE
import com.danielfitoussi.swapcard.loading.STOP_TIMEOUT_MILLIS
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/** How long the typed text must stay unchanged before it is searched. */
const val SEARCH_PAUSE_MILLIS = 500L

private const val KEY_QUERY = "query"
private const val KEY_CARD = "cardId"
private const val KEY_VERSION = "version"

@Inject
class PickCardViewModel(
    @Assisted private val savedState: SavedStateHandle,
    private val cards: CardRepository,
    private val chosenCards: ChosenCardStore
) : ViewModel() {
    @AssistedFactory
    fun interface Factory {
        fun create(savedState: SavedStateHandle): PickCardViewModel
    }

    // choice covers the results while a card's versions are shown.
    private data class Model(
        val query: String,
        val results: SearchResults = SearchResults.Empty,
        val choice: PickCardUiState.VersionChoice? = null,
        val isUsed: Boolean = false
    ) {
        fun toUiState(): PickCardUiState = when {
            isUsed -> PickCardUiState.Used
            choice != null -> choice
            else -> PickCardUiState.Search(query, results)
        }
    }

    private val model = MutableStateFlow(Model(query = savedState.get<String>(KEY_QUERY).orEmpty()))

    val uiState: StateFlow<PickCardUiState> = model.map { it.toUiState() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), model.value.toUiState())

    private var searchJob: Job? = null
    private var versionsJob: Job? = null

    // The text the latest search was started for.
    private var searched = ""

    // The card that was open when the app was killed; the first answer that arrives reopens it (SL7).
    private var cardToRestore: String? = savedState[KEY_CARD]

    init {
        search(pause = 0)
    }

    fun onEvent(event: PickCardEvent) {
        when (event) {
            is PickCardEvent.QueryChanged -> type(event.query)
            PickCardEvent.Search -> search(pause = 0)
            is PickCardEvent.CardTapped -> open(event.card)
            is PickCardEvent.VersionChosen -> choose(event.version)
            PickCardEvent.UseCard -> useCard()
            PickCardEvent.CloseVersions -> closeVersions()
            PickCardEvent.RetryVersions -> model.value.choice?.let { loadVersions(it.card) }
        }
    }

    private fun type(query: String) {
        if (query == model.value.query) return
        forgetCard()
        savedState[KEY_QUERY] = query
        model.update { it.copy(query = query) }
        if (query.trim() != searched) search(pause = SEARCH_PAUSE_MILLIS)
    }

    // A new search cancels the one before it, so an older answer is never shown.
    private fun search(pause: Long) {
        searchJob?.cancel()
        val name = model.value.query.trim()
        searched = name
        if (name.isEmpty()) {
            model.update { it.copy(results = SearchResults.Empty) }
            return
        }
        model.update { it.copy(results = SearchResults.Searching) }
        searchJob = viewModelScope.launch {
            delay(pause)
            val results = cards.resultsFor(name)
            model.update { it.copy(results = results) }
            if (results is SearchResults.Found || results == SearchResults.NoMatch) restoreCard(results)
        }
    }

    private fun restoreCard(results: SearchResults) {
        val id = cardToRestore ?: return
        val card = (results as? SearchResults.Found)?.cards?.firstOrNull { it.id == id }
        if (card == null) forgetCard() else loadVersions(card)
        cardToRestore = null
    }

    private fun open(card: Card) {
        forgetCard()
        savedState[KEY_CARD] = card.id
        loadVersions(card)
    }

    private fun loadVersions(card: Card) {
        versionsJob?.cancel()
        model.update { it.copy(choice = PickCardUiState.VersionChoice(card, Versions.Loading)) }
        versionsJob = viewModelScope.launch {
            val saved = savedState.get<String>(KEY_VERSION)?.let(CardVersion::valueOf)
            val versions = cards.versionsOf(card, saved)
            model.update { it.copy(choice = PickCardUiState.VersionChoice(card, versions)) }
        }
    }

    // Only a version the card source lists can be chosen (M3.1).
    private fun choose(version: CardVersion) {
        val choice = model.value.choice ?: return
        val offered = choice.versions as? Versions.Offered ?: return
        if (version in offered.versions) {
            savedState[KEY_VERSION] = version.name
            model.update { it.copy(choice = choice.copy(versions = offered.copy(chosen = version))) }
        }
    }

    private fun useCard() {
        val choice = model.value.choice
        val version = (choice?.versions as? Versions.Offered)?.chosen
        if (choice == null || version == null || model.value.isUsed) return
        chosenCards.choose(ChosenCard(choice.card, version))
        model.update { it.copy(isUsed = true) }
    }

    private fun closeVersions() {
        versionsJob?.cancel()
        forgetCard()
        model.update { it.copy(choice = null) }
    }

    private fun forgetCard() {
        cardToRestore = null
        savedState.remove<String>(KEY_CARD)
        savedState.remove<String>(KEY_VERSION)
    }
}

private suspend fun CardRepository.resultsFor(name: String): SearchResults = try {
    val found = search(name, FIRST_PAGE).cards
    if (found.isEmpty()) SearchResults.NoMatch else SearchResults.Found(found)
} catch (expected: CardSourceUnreachableException) {
    SearchResults.Unreachable
} catch (expected: IOException) {
    SearchResults.Offline
}

// saved stays chosen only if the card still lists it.
private suspend fun CardRepository.versionsOf(card: Card, saved: CardVersion?): Versions = try {
    val offered = variants(card.id).versions
    Versions.Offered(offered, saved?.takeIf { it in offered })
} catch (expected: CardSourceUnreachableException) {
    Versions.Unreachable
} catch (expected: IOException) {
    Versions.Offline
}

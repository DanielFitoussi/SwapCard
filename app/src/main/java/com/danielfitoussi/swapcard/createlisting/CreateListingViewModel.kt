package com.danielfitoussi.swapcard.createlisting

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardRepository
import com.danielfitoussi.swapcard.domain.CardSourceUnreachableException
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.ChosenCardStore
import com.danielfitoussi.swapcard.domain.ListingField
import com.danielfitoussi.swapcard.domain.ListingFields
import com.danielfitoussi.swapcard.domain.PublishListingResult
import com.danielfitoussi.swapcard.domain.PublishListingUseCase
import com.danielfitoussi.swapcard.domain.firstEmptyField
import com.danielfitoussi.swapcard.loading.STOP_TIMEOUT_MILLIS
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

private const val KEY_CONDITION = "condition"
private const val KEY_PRICE = "price"
private const val KEY_DESCRIPTION = "description"
private const val KEY_CONTACT = "contact"
private const val KEY_OPEN_TO_TRADE = "openToTrade"
private const val KEY_CARD = "cardId"
private const val KEY_VERSION = "version"

// What was typed before the app was killed (SL7).
private fun SavedStateHandle.fields() = ListingFields(
    condition = get<String>(KEY_CONDITION)?.let(CardCondition::valueOf),
    price = get<String>(KEY_PRICE).orEmpty(),
    description = get<String>(KEY_DESCRIPTION).orEmpty(),
    contactDetails = get<String>(KEY_CONTACT).orEmpty(),
    openToTrade = get<Boolean>(KEY_OPEN_TO_TRADE) == true
)

@Inject
class CreateListingViewModel(
    @Assisted private val savedState: SavedStateHandle,
    private val publishListing: PublishListingUseCase,
    private val cards: CardRepository,
    private val chosenCards: ChosenCardStore
) : ViewModel() {
    @AssistedFactory
    fun interface Factory {
        fun create(savedState: SavedStateHandle): CreateListingViewModel
    }

    private data class Model(val form: CreateListingUiState.Form, val isPublished: Boolean = false) {
        fun toUiState(): CreateListingUiState = if (isPublished) CreateListingUiState.Published else form
    }

    private val model = MutableStateFlow(Model(CreateListingUiState.Form(CardSlot.None, savedState.fields())))

    val uiState: StateFlow<CreateListingUiState> = model.map { it.toUiState() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), model.value.toUiState())

    private var restoreJob: Job? = null

    init {
        // The store is empty after the app was killed, so null never forgets the saved card.
        viewModelScope.launch { chosenCards.chosenCard.collect { card -> card?.let(::use) } }
        if (chosenCards.chosenCard.value == null) restore()
    }

    fun onEvent(event: CreateListingEvent) {
        when (event) {
            is CreateListingEvent.ConditionChanged ->
                type(KEY_CONDITION, event.condition.name) { copy(condition = event.condition) }
            is CreateListingEvent.PriceChanged -> type(KEY_PRICE, event.price) { copy(price = event.price) }
            is CreateListingEvent.DescriptionChanged ->
                type(KEY_DESCRIPTION, event.description) { copy(description = event.description) }
            is CreateListingEvent.ContactChanged ->
                type(KEY_CONTACT, event.contactDetails) { copy(contactDetails = event.contactDetails) }
            is CreateListingEvent.OpenToTradeChanged ->
                type(KEY_OPEN_TO_TRADE, event.openToTrade) { copy(openToTrade = event.openToTrade) }
            CreateListingEvent.Publish -> publish()
            CreateListingEvent.RetryCard -> restore()
            is CreateListingEvent.ErrorHandled -> change { copy(handledErrorId = event.errorId) }
        }
    }

    override fun onCleared() {
        chosenCards.clear()
    }

    private fun change(change: CreateListingUiState.Form.() -> CreateListingUiState.Form) {
        model.update { it.copy(form = it.form.change()) }
    }

    private fun type(key: String, saved: Any, typed: ListingFields.() -> ListingFields) {
        savedState[key] = saved
        change { copy(fields = fields.typed()) }
    }

    private fun use(card: ChosenCard) {
        restoreJob?.cancel()
        savedState[KEY_CARD] = card.card.id
        savedState[KEY_VERSION] = card.version.name
        change {
            copy(
                card = CardSlot.Chosen(card),
                error = error.takeUnless { it == CreateListingError.NoCardOrVersion }
            )
        }
    }

    // Asks the card source for the saved card again; its answer goes through the store.
    private fun restore() {
        val id = savedState.get<String>(KEY_CARD) ?: return
        val version = savedState.get<String>(KEY_VERSION)?.let(CardVersion::valueOf) ?: return
        change { copy(card = CardSlot.Restoring) }
        // A second Retry replaces the first, so a new choice cancels every restore.
        restoreJob?.cancel()
        restoreJob = viewModelScope.launch {
            try {
                val card = cards.card(id)
                if (card == null) forgetCard() else chosenCards.choose(ChosenCard(card, version))
            } catch (expected: IOException) {
                change { copy(card = CardSlot.NotRestored) }
            }
        }
    }

    private fun forgetCard() {
        savedState.remove<String>(KEY_CARD)
        savedState.remove<String>(KEY_VERSION)
        change { copy(card = CardSlot.None) }
    }

    private fun publish() {
        val form = model.value.form
        if (form.isPublishing) return
        change { copy(isPublishing = true, error = null, errorField = null) }
        viewModelScope.launch {
            try {
                finish(publishListing((form.card as? CardSlot.Chosen)?.card, form.fields), form.fields)
            } catch (expected: CardSourceUnreachableException) {
                fail(CreateListingError.Unreachable)
            } catch (expected: IOException) {
                fail(CreateListingError.Offline)
            }
        }
    }

    private fun finish(result: PublishListingResult, fields: ListingFields) {
        when (result) {
            PublishListingResult.Published -> {
                forgetCard()
                chosenCards.clear()
                model.update { it.copy(isPublished = true) }
            }
            PublishListingResult.NoCardOrVersion -> fail(CreateListingError.NoCardOrVersion)
            PublishListingResult.Incomplete -> fail(CreateListingError.Incomplete, firstEmptyField(fields))
            PublishListingResult.InvalidPrice -> fail(CreateListingError.InvalidPrice, ListingField.Price)
            // The app is on its way to Log in; nothing was published.
            PublishListingResult.SignedOut -> change { copy(isPublishing = false) }
        }
    }

    private fun fail(reason: CreateListingError, field: ListingField? = null) {
        change { copy(isPublishing = false, error = reason, errorField = field, errorId = errorId + 1) }
    }
}

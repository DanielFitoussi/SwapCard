package com.danielfitoussi.swapcard.createlisting

import androidx.compose.runtime.Composable
import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardCondition
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.ChosenCard
import com.danielfitoussi.swapcard.domain.ListingField
import com.danielfitoussi.swapcard.domain.ListingFields
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews

private val EmptyForm = CreateListingUiState.Form(CardSlot.None, ListingFields(null, "", "", "", false))

private val PreviewForm = CreateListingUiState.Form(
    card = CardSlot.Chosen(
        ChosenCard(Card("base1-4", "Charizard", "Base Set", imageUrl = null), CardVersion.Holo)
    ),
    fields = ListingFields(CardCondition.NearMint, "120.00", "Light edge wear, no creases.", "Discord alexr", true)
)

@ThemePreviews
@Composable
private fun CreateListingContentPreview() {
    CreateScreenPreview(EmptyForm)
}

@ThemePreviews
@Composable
private fun CreateListingCardChosenPreview() {
    CreateScreenPreview(PreviewForm)
}

@ThemePreviews
@Composable
private fun CreateListingRestoringPreview() {
    CreateScreenPreview(EmptyForm.copy(card = CardSlot.Restoring))
}

@ThemePreviews
@Composable
private fun CreateListingNotRestoredPreview() {
    CreateScreenPreview(EmptyForm.copy(card = CardSlot.NotRestored))
}

@ThemePreviews
@Composable
private fun CreateListingPublishingPreview() {
    CreateScreenPreview(PreviewForm.copy(isPublishing = true))
}

@ThemePreviews
@Composable
private fun CreateListingMissingPreview() {
    CreateScreenPreview(
        PreviewForm.copy(
            fields = PreviewForm.fields.copy(description = ""),
            error = CreateListingError.Incomplete,
            errorField = ListingField.Description
        )
    )
}

@ThemePreviews
@Composable
private fun CreateListingNoCardPreview() {
    CreateScreenPreview(EmptyForm.copy(error = CreateListingError.NoCardOrVersion))
}

@ThemePreviews
@Composable
private fun CreateListingInvalidPricePreview() {
    CreateScreenPreview(
        PreviewForm.copy(
            fields = PreviewForm.fields.copy(price = "0"),
            error = CreateListingError.InvalidPrice,
            errorField = ListingField.Price
        )
    )
}

@ThemePreviews
@Composable
private fun CreateListingOfflinePreview() {
    CreateScreenPreview(PreviewForm.copy(error = CreateListingError.Offline))
}

@ThemePreviews
@Composable
private fun CreateListingUnreachablePreview() {
    CreateScreenPreview(PreviewForm.copy(error = CreateListingError.Unreachable))
}

@ThemePreviews
@Composable
private fun CreateListingPublishedPreview() {
    CreateScreenPreview(CreateListingUiState.Published)
}

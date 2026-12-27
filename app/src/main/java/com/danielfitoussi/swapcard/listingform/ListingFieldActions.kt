package com.danielfitoussi.swapcard.listingform

import com.danielfitoussi.swapcard.domain.CardCondition

// What the form reports when the seller changes a field.
class ListingFieldActions(
    val onCondition: (CardCondition) -> Unit,
    val onPrice: (String) -> Unit,
    val onDescription: (String) -> Unit,
    val onContact: (String) -> Unit,
    val onOpenToTrade: (Boolean) -> Unit
)

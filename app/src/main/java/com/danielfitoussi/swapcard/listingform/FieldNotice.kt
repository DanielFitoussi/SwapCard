package com.danielfitoussi.swapcard.listingform

import com.danielfitoussi.swapcard.domain.ListingField

// A message that belongs to one field: it shows directly above it, and the field takes focus.
// isHandled and onHandled make that happen once per errorId, not again after a rotation.
class FieldNotice(
    val field: ListingField,
    val message: String,
    val errorId: Int,
    val isHandled: Boolean,
    val onHandled: () -> Unit
)

package com.danielfitoussi.swapcard.ui

// A message that belongs to one field: it shows directly above it, and the field takes focus.
// isHandled and onHandled make that happen once per errorId, not again after a rotation.
class Notice(
    val message: String,
    val errorId: Int,
    val isHandled: Boolean,
    val onHandled: () -> Unit
)

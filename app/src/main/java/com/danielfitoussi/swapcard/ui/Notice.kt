package com.danielfitoussi.swapcard.ui

// A message that belongs to one place: it shows directly above it and is brought into view.
// isHandled and onHandled make that happen once per errorId, not again after a rotation.
// takesFocus is false above a button, or where the message must not point at a field.
class Notice(
    val message: String,
    val errorId: Int,
    val isHandled: Boolean,
    val takesFocus: Boolean = true,
    val onHandled: () -> Unit
)

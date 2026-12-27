package com.danielfitoussi.swapcard.domain

// A password as typed. Its text never shows in a log, a UiState printout or a failed assertion.
data class Password(val value: String) {
    override fun toString() = "Password(hidden)"
}

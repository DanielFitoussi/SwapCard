package com.danielfitoussi.swapcard.ui

// The sizes TCGdex offers for a card image: Low is 245 x 337 pixels, High is 600 x 825.
enum class CardImageSize(private val file: String) {
    Low("low.webp"),
    High("high.webp");

    // TCGdex sends an address without size or ending. Null when the card has no image.
    fun addressOf(imageUrl: String?): String? = imageUrl?.let { "$it/$file" }
}

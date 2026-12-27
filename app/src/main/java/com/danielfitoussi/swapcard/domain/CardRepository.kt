package com.danielfitoussi.swapcard.domain

import java.io.IOException

// The card source. Both functions throw IOException when there is no network, and
// CardSourceUnreachableException when the source itself cannot be reached.
interface CardRepository {
    // The cards whose name matches; an empty list when none does (M2.2).
    suspend fun search(name: String): List<Card>

    suspend fun variants(cardId: String): CardVariants
}

class CardSourceUnreachableException(cause: Throwable? = null) : IOException(cause)

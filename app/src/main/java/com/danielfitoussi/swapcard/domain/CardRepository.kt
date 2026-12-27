package com.danielfitoussi.swapcard.domain

import java.io.IOException

// The card source. Every function throws IOException when there is no network, and
// CardSourceUnreachableException when the source itself cannot be reached.
interface CardRepository {
    // One card by its id, or null when the source has none.
    suspend fun card(cardId: String): Card?

    // The cards whose name matches; an empty list when none does (M2.2).
    suspend fun search(name: String): List<Card>

    // An id the source no longer has gives no versions, so publish answers NoCardOrVersion.
    suspend fun variants(cardId: String): CardVariants
}

class CardSourceUnreachableException(cause: Throwable? = null) : IOException(cause)

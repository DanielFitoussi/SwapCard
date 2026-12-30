package com.danielfitoussi.swapcard.domain

import java.io.IOException

/** The number of the first page of a search. */
const val FIRST_PAGE = 1

// The card source. Every function throws IOException when there is no network, and
// CardSourceUnreachableException when the source itself cannot be reached.
interface CardRepository {
    // One card by its id, or null when the source has none.
    suspend fun card(cardId: String): Card?

    // One page of the cards whose name matches; an empty page when none does (M2.2).
    // Cards that exist only in a phone game are left out (M2.4).
    suspend fun search(name: String, page: Int): CardPage

    // An id the source no longer has gives no versions, so publish answers NoCardOrVersion.
    suspend fun variants(cardId: String): CardVariants
}

class CardSourceUnreachableException(cause: Throwable? = null) : IOException(cause)

package com.danielfitoussi.swapcard.testing

import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import java.io.IOException

// Answers nothing until a test calls emit or fail.
class FakeListingRepository : ListingRepository {
    private val result = MutableStateFlow<Result<List<Listing>>?>(null)

    override fun listings(): Flow<List<Listing>> = result.filterNotNull().map { it.getOrThrow() }

    fun emit(listings: List<Listing>) {
        result.value = Result.success(listings)
    }

    fun fail() {
        result.value = Result.failure(IOException("fake failure"))
    }

    fun stopAnswering() {
        result.value = null
    }
}

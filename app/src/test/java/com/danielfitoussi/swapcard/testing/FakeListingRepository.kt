package com.danielfitoussi.swapcard.testing

import com.danielfitoussi.swapcard.domain.Listing
import com.danielfitoussi.swapcard.domain.ListingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import java.io.IOException

// Answers nothing until a test calls emit or fail, or emitMine or failMine for myListings.
class FakeListingRepository : ListingRepository {
    private val result = MutableStateFlow<Result<List<Listing>>?>(null)
    private val mine = MutableStateFlow<Result<List<Listing>>?>(null)

    override fun listings(): Flow<List<Listing>> = result.answers()

    override fun myListings(): Flow<List<Listing>> = mine.answers()

    fun emit(listings: List<Listing>) {
        result.value = Result.success(listings)
    }

    fun fail() {
        result.value = Result.failure(IOException("fake failure"))
    }

    fun stopAnswering() {
        result.value = null
    }

    fun emitMine(listings: List<Listing>) {
        mine.value = Result.success(listings)
    }

    fun failMine() {
        mine.value = Result.failure(IOException("fake failure"))
    }

    fun stopAnsweringMine() {
        mine.value = null
    }

    private fun MutableStateFlow<Result<List<Listing>>?>.answers(): Flow<List<Listing>> =
        filterNotNull().map { it.getOrThrow() }
}

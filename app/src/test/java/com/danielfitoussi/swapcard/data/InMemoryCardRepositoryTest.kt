package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.CardVersion
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InMemoryCardRepositoryTest {

    private val repository = InMemoryCardRepository()

    @Test
    fun extra_search_matchesPartOfNameIgnoringCase() = runTest {
        assertEquals(listOf("Pikachu"), repository.search("KACH").map { it.name })
    }

    @Test
    fun m3_1_samplePikachu_hasNoHolo() = runTest {
        val pikachu = repository.search("Pikachu").single()

        assertEquals(listOf(CardVersion.Normal, CardVersion.Reverse), repository.variants(pikachu.id).versions)
    }
}

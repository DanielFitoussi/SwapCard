package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.FIRST_PAGE
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryCardRepositoryTest {

    private val repository = InMemoryCardRepository()

    @Test
    fun extra_search_matchesPartOfNameIgnoringCase() = runTest {
        assertEquals(listOf("Pikachu"), repository.search("KACH", FIRST_PAGE).cards.map { it.name })
    }

    @Test
    fun extra_cardById_findsOrNull() = runTest {
        assertEquals("Pikachu", repository.card("base1-58")?.name)
        assertNull(repository.card("unknown"))
    }

    @Test
    fun extra_variantsOfUnknownCard_areEmpty() = runTest {
        assertEquals(emptyList<CardVersion>(), repository.variants("unknown").versions)
    }

    @Test
    fun m3_1_samplePikachu_hasNoHolo() = runTest {
        val pikachu = repository.search("Pikachu", FIRST_PAGE).cards.single()

        assertEquals(listOf(CardVersion.Normal, CardVersion.Reverse), repository.variants(pikachu.id).versions)
    }
}

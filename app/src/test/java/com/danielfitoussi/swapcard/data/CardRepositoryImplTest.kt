package com.danielfitoussi.swapcard.data

import com.danielfitoussi.swapcard.data.remote.TcgdexApi
import com.danielfitoussi.swapcard.data.remote.appHttpClient
import com.danielfitoussi.swapcard.domain.Card
import com.danielfitoussi.swapcard.domain.CardPage
import com.danielfitoussi.swapcard.domain.CardSourceUnreachableException
import com.danielfitoussi.swapcard.domain.CardVersion
import com.danielfitoussi.swapcard.domain.FIRST_PAGE
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.close
import io.ktor.utils.io.writeStringUtf8
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private const val SETS = """[{"id":"base1","name":"Base Set","cardCount":{"total":102}},
    {"id":"swsh3","name":"Darkness Ablaze"},{"id":"P-A","name":"Promos-A"},{"id":"A1","name":"Genetic Apex"}]"""
private const val POCKET = """{"id":"tcgp","name":"Pokemon TCG Pocket",
    "sets":[{"id":"P-A","name":"Promos-A"},{"id":"A1","name":"Genetic Apex"}]}"""

// The second card has no image, as 46 of the 246 Pikachu on 30.12.2026.
private const val PIKACHUS = """[{"id":"base1-58","localId":"58","name":"Pikachu","image":"https://example.com/58"},
    {"id":"swsh3-065","localId":"065","name":"Pikachu V"}]"""
private const val FURRET = """{"id":"swsh3-136","localId":"136","name":"Furret","image":"https://example.com/136",
    "set":{"id":"swsh3","name":"Darkness Ablaze"},"variants":{"firstEdition":true,"holo":false,"normal":true,"reverse":true,"wPromo":true}}"""

private typealias Answer = suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData

private fun json(body: String): Answer = { respondJson(body) }

private fun MockRequestHandleScope.respondJson(body: String) =
    respond(body, headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))

/** The repository over the app's own HTTP client, with TCGdex played by a [MockEngine]. */
@OptIn(ExperimentalCoroutinesApi::class)
class CardRepositoryImplTest {

    // What each path answers; a test replaces the one it is about.
    private val answers = mutableMapOf("sets" to json(SETS), "series/tcgp" to json(POCKET), "cards" to json(PIKACHUS))
    private val asked = mutableListOf<HttpRequestData>()

    private fun HttpRequestData.path() = url.encodedPath.removePrefix("/v2/en/")

    private fun askedFor(path: String) = asked.filter { it.path() == path }

    // Runs in the test's virtual time, so a time-out takes no real time.
    private fun TestScope.repository(): CardRepositoryImpl {
        val config = MockEngineConfig().apply {
            dispatcher = StandardTestDispatcher(testScheduler)
            addHandler { request ->
                asked += request
                val answer = answers[request.path()]
                if (answer == null) respondError(HttpStatusCode.NotFound) else answer(request)
            }
        }
        return CardRepositoryImpl(TcgdexApi(appHttpClient(MockEngine(config))))
    }

    private suspend fun failureOf(action: suspend () -> Unit): IOException? = try {
        action()
        null
    } catch (expected: IOException) {
        expected
    }

    private suspend fun TestScope.searchFailure(answer: Answer): IOException? {
        answers["cards"] = answer
        val repository = repository()
        return failureOf { repository.search("pikachu", FIRST_PAGE) }
    }

    private fun assertOffline(failure: IOException?) {
        assertTrue("no failure", failure != null)
        assertFalse("$failure", failure is CardSourceUnreachableException)
    }

    private fun assertUnreachable(failure: IOException?) =
        assertTrue("$failure", failure is CardSourceUnreachableException)

    private fun cardsJson(count: Int) =
        (1..count).joinToString(",", "[", "]") { """{"id":"base1-$it","localId":"$it","name":"Card $it"}""" }

    @Test
    fun m2_1_search_givesNameAndSet() = runTest {
        val card = repository().search("pikachu", FIRST_PAGE).cards.first()

        assertEquals(listOf("base1-58", "Pikachu", "Base Set"), listOf(card.id, card.name, card.setName))
        assertEquals("pikachu", askedFor("cards").single().url.parameters["name"])
        assertEquals("https://api.tcgdex.net/v2/en/sets", askedFor("sets").single().url.toString())
    }

    @Test
    fun m2_1_search_givesImage() = runTest {
        val card = repository().search("pikachu", FIRST_PAGE).cards.first()

        assertEquals("https://example.com/58", card.imageUrl)
    }

    // The way a chosen card is asked for again after the app was killed.
    @Test
    fun m2_1_cardById_givesImage() = runTest {
        answers["cards/swsh3-136"] = json(FURRET)

        assertEquals("https://example.com/136", repository().card("swsh3-136")?.imageUrl)
    }

    @Test
    fun m2_2_noMatch_isEmptyPage() = runTest {
        answers["cards"] = json("[]")

        assertEquals(CardPage(emptyList(), hasMore = false), repository().search("zzz", FIRST_PAGE))
    }

    // The server filters: it wants the parameter once for each hidden set.
    @Test
    fun m2_4_search_leavesOutEveryPocketSet() = runTest {
        repository().search("pikachu", FIRST_PAGE)

        assertEquals(listOf("neq:P-A", "neq:A1"), askedFor("cards").single().url.parameters.getAll("set.id"))
    }

    @Test
    fun m3_1_variants_offerOnlyListedVersions() = runTest {
        answers["cards/swsh3-136"] = json(FURRET)

        val variants = repository().variants("swsh3-136")

        assertEquals(listOf(CardVersion.Normal, CardVersion.Reverse), variants.versions)
    }

    @Test
    fun m4_5_noNetwork_isOffline() = runTest {
        assertOffline(searchFailure { throw UnknownHostException("api.tcgdex.net") })
    }

    @Test
    fun m4_5_slowAnswer_isOffline() = runTest {
        assertOffline(searchFailure { awaitCancellation() })
        assertEquals(10_000, currentTime)
    }

    // The answer starts, stops halfway, and the engine's socket time-out ends it.
    @Test
    fun m4_5_answerThatStops_isOffline() = runTest {
        val halfAnswer = ByteChannel(autoFlush = true)
        halfAnswer.writeStringUtf8("""[{"id":""")
        halfAnswer.close(SocketTimeoutException("Read timed out"))

        val failure = searchFailure {
            respond(halfAnswer, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }

        assertOffline(failure)
    }

    // The engine keeps the connect and socket limits itself, so here only the settings show.
    @Test
    fun extra_everyRequest_hasItsTimeLimits() = runTest {
        repository().search("pikachu", FIRST_PAGE)

        val limits = asked.associate { it.path() to it.getCapabilityOrNull(HttpTimeoutCapability) }
        val expected = mapOf("sets" to 20_000L, "series/tcgp" to 10_000L, "cards" to 10_000L)
        assertEquals(expected.mapValues { 5_000L }, limits.mapValues { it.value?.connectTimeoutMillis })
        assertEquals(expected, limits.mapValues { it.value?.requestTimeoutMillis })
        assertEquals(expected, limits.mapValues { it.value?.socketTimeoutMillis })
    }

    @Test
    fun extra_setsAfter15Seconds_searchWorks() = runTest {
        answers["sets"] = {
            delay(15_000)
            respondJson(SETS)
        }

        assertEquals(2, repository().search("pikachu", FIRST_PAGE).cards.size)
        assertEquals(15_000, currentTime)
    }

    @Test
    fun m4_5_setsAfter20Seconds_isOffline() = runTest {
        answers["sets"] = { awaitCancellation() }
        val repository = repository()

        assertOffline(failureOf { repository.search("pikachu", FIRST_PAGE) })
        assertEquals(20_000, currentTime)
    }

    // Ktor's connect time-out is a java.net.ConnectException, as a refused connection is.
    @Test
    fun m4_5_connectTimeout_isOffline() = runTest {
        assertOffline(searchFailure { throw ConnectTimeoutException("Connect timeout has expired") })
    }

    @Test
    fun m4_5_droppedConnection_isOffline() = runTest {
        assertOffline(searchFailure { throw SocketException("Connection reset") })
    }

    @Test
    fun m5_1_refusedConnection_isUnreachable() = runTest {
        assertUnreachable(searchFailure { throw ConnectException("Connection refused") })
    }

    @Test
    fun m5_1_status500_isUnreachable() = runTest {
        assertUnreachable(searchFailure { respondError(HttpStatusCode.InternalServerError) })
    }

    @Test
    fun m5_1_webPage_isUnreachable() = runTest {
        val failure = searchFailure {
            respond("<html></html>", headers = headersOf(HttpHeaders.ContentType, "text/html; charset=utf-8"))
        }

        assertUnreachable(failure)
    }

    @Test
    fun m5_1_brokenJson_isUnreachable() = runTest {
        assertUnreachable(searchFailure(json("""[{"id":""")))
    }

    // An error answer for one card, unlike a 404, is not "no such card".
    @Test
    fun m5_1_cardStatus403_isUnreachable() = runTest {
        answers["cards/swsh3-136"] = { respondError(HttpStatusCode.Forbidden) }
        val repository = repository()

        assertUnreachable(failureOf { repository.variants("swsh3-136") })
    }

    @Test
    fun extra_search_asksForItsPage() = runTest {
        repository().search("pikachu", page = 3)

        val parameters = askedFor("cards").single().url.parameters
        assertEquals("3", parameters["pagination:page"])
        assertEquals("20", parameters["pagination:itemsPerPage"])
    }

    @Test
    fun extra_fullPage_hasMore() = runTest {
        answers["cards"] = json(cardsJson(count = 20))

        assertTrue(repository().search("card", FIRST_PAGE).hasMore)
    }

    @Test
    fun extra_shortPage_isTheLast() = runTest {
        answers["cards"] = json(cardsJson(count = 19))

        assertFalse(repository().search("card", FIRST_PAGE).hasMore)
    }

    // A set released after the list was loaded.
    @Test
    fun extra_unknownSet_isLeftOut() = runTest {
        answers["cards"] = json("""[{"id":"new1-1","localId":"1","name":"Pikachu"},
            {"id":"base1-58","localId":"58","name":"Pikachu"}]""")

        assertEquals(listOf("base1-58"), repository().search("pikachu", FIRST_PAGE).cards.map { it.id })
    }

    @Test
    fun extra_missingImage_isRead() = runTest {
        val page = repository().search("pikachu", FIRST_PAGE)

        assertEquals(Card("swsh3-065", "Pikachu V", "Darkness Ablaze", imageUrl = null), page.cards.last())
    }

    @Test
    fun extra_sets_areAskedOnce() = runTest {
        val repository = repository()

        repository.search("pikachu", FIRST_PAGE)
        repository.search("eevee", FIRST_PAGE)

        assertEquals(1, askedFor("sets").size)
        assertEquals(1, askedFor("series/tcgp").size)
        assertEquals(2, askedFor("cards").size)
    }

    // The search starts while the list is still on its way, and waits for it.
    @Test
    fun extra_loadSets_thenSearch_asksOnce() = runTest {
        answers["sets"] = {
            delay(1_000)
            respondJson(SETS)
        }
        val repository = repository()

        launch { repository.loadSets() }
        runCurrent()
        assertEquals(1, askedFor("sets").size)
        assertEquals(2, repository.search("pikachu", FIRST_PAGE).cards.size)

        assertEquals(1, askedFor("sets").size)
        assertEquals(1, askedFor("series/tcgp").size)
    }

    // Pick card is closed while the list is on its way.
    @Test
    fun extra_cancelledSets_keepNothing_thenAskAgain() = runTest {
        answers["sets"] = { awaitCancellation() }
        val repository = repository()
        val load = launch { repository.loadSets() }
        runCurrent()
        load.cancelAndJoin()
        answers["sets"] = json(SETS)

        assertEquals(2, repository.search("pikachu", FIRST_PAGE).cards.size)

        assertEquals(2, askedFor("sets").size)
        assertEquals(2, askedFor("series/tcgp").size)
    }

    @Test
    fun extra_setsFail_searchFails_thenAsksAgain() = runTest {
        listOf("sets", "series/tcgp").forEach { path ->
            val working = answers.getValue(path)
            answers[path] = { respondError(HttpStatusCode.InternalServerError) }
            val repository = repository()
            assertUnreachable(failureOf { repository.search("pikachu", FIRST_PAGE) })
            answers[path] = working

            assertEquals(2, repository.search("pikachu", FIRST_PAGE).cards.size)
        }
    }

    @Test
    fun extra_card_givesItsSet() = runTest {
        answers["cards/swsh3-136"] = json(FURRET)

        val card = repository().card("swsh3-136")

        assertEquals(listOf("swsh3-136", "Furret", "Darkness Ablaze"), listOf(card?.id, card?.name, card?.setName))
    }

    @Test
    fun extra_unknownCard_isNull() = runTest {
        assertNull(repository().card("nope-1"))
    }

    @Test
    fun extra_unknownCard_hasNoVersions() = runTest {
        assertEquals(emptyList<CardVersion>(), repository().variants("nope-1").versions)
    }
}

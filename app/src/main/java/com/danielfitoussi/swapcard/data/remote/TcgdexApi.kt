package com.danielfitoussi.swapcard.data.remote

import com.danielfitoussi.swapcard.domain.CardSourceUnreachableException
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import io.ktor.http.appendPathSegments
import io.ktor.serialization.ContentConvertException
import java.io.IOException
import java.net.ConnectException

/** How many cards one page of a search holds. */
const val CARDS_PER_PAGE = 20

// The list of all sets took up to 10.1 seconds on 30.12.2026, so it gets more time than the rest.
private const val SETS_TIMEOUT_MILLIS = 20_000L

// The requests to TCGdex. Every function throws CardSourceUnreachableException when the source
// refuses the connection, answers with an error or sends something unreadable. Any other
// IOException, a time-out included, means no network.
class TcgdexApi(private val client: HttpClient) {

    // The server leaves out the cards of the hidden sets, so a page is still full.
    suspend fun cards(name: String, page: Int, hiddenSetIds: List<String>): List<CardBriefDto> = ask {
        client.get("cards") {
            parameter("name", name)
            hiddenSetIds.forEach { parameter("set.id", "neq:$it") }
            parameter("pagination:page", page)
            parameter("pagination:itemsPerPage", CARDS_PER_PAGE)
        }.body()
    }

    // Null when TCGdex has no card with this id.
    suspend fun card(id: String): CardDto? = ask {
        try {
            client.get("cards") { url { appendPathSegments(id) } }.body<CardDto>()
        } catch (expected: ClientRequestException) {
            if (expected.response.status != HttpStatusCode.NotFound) throw expected
            null
        }
    }

    // The socket limit counts the silence before the answer too, so both limits are raised.
    suspend fun sets(): List<SetDto> = ask {
        client.get("sets") {
            timeout {
                requestTimeoutMillis = SETS_TIMEOUT_MILLIS
                socketTimeoutMillis = SETS_TIMEOUT_MILLIS
            }
        }.body()
    }

    // The sets of Pokemon TCG Pocket, a phone game.
    suspend fun pocketSets(): List<SetDto> = ask { client.get("series/tcgp").body<SeriesDto>().sets }

    private suspend fun <T> ask(request: suspend () -> T): T = try {
        readable(request)
    } catch (e: ResponseException) {
        throw CardSourceUnreachableException(e)
    } catch (e: ConnectException) {
        throw e.asCardFailure()
    }

    // A web page has no JSON to read, and broken JSON cannot be converted.
    private suspend fun <T> readable(request: suspend () -> T): T = try {
        request()
    } catch (e: NoTransformationFoundException) {
        throw CardSourceUnreachableException(e)
    } catch (e: ContentConvertException) {
        throw CardSourceUnreachableException(e)
    }
}

// Ktor's connect time-out is a ConnectException too, but it means no network, as every time-out does.
private fun ConnectException.asCardFailure(): IOException =
    if (this is ConnectTimeoutException) this else CardSourceUnreachableException(this)

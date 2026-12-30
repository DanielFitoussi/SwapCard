package com.danielfitoussi.swapcard.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

// The slash at the end keeps "en" when a path is added.
private const val TCGDEX_URL = "https://api.tcgdex.net/v2/en/"
private const val CONNECT_TIMEOUT_MILLIS = 5_000L
private const val REQUEST_TIMEOUT_MILLIS = 10_000L

// How long an answer may stop halfway. The Android engine does not end such an answer at the
// request's limit, and would wait 100 seconds.
private const val SOCKET_TIMEOUT_MILLIS = 10_000L

// The app's one HTTP client; only the graph builds it (D1). A test passes a fake engine and gets
// the same settings.
fun appHttpClient(engine: HttpClientEngine): HttpClient = HttpClient(engine) {
    // An answer of 300 or above is thrown as a ResponseException.
    expectSuccess = true
    defaultRequest { url(TCGDEX_URL) }
    install(HttpTimeout) {
        connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
        requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
        socketTimeoutMillis = SOCKET_TIMEOUT_MILLIS
    }
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

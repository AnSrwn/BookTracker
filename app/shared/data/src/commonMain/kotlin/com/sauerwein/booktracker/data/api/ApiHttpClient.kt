package com.sauerwein.booktracker.data.api

import com.sauerwein.booktracker.data.auth.AccessTokens
import com.sauerwein.booktracker.data.auth.installBearerAuth
import com.sauerwein.booktracker.data.config.CurrentEnvironment
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.Url
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Singleton

/** Calls the backend of the current environment as the signed-in user. */
@Singleton
internal class ApiHttpClient(
    engine: HttpClientEngine,
    tokens: AccessTokens,
    @PublishedApi internal val environment: CurrentEnvironment,
) {
    @PublishedApi
    internal val http =
        HttpClient(engine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }

            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 20_000
            }

            installBearerAuth(tokens, apiHost = { Url(environment.value.apiBaseUrl).host })
        }

    /** Null on any failure: no network, an error status or an unreadable answer. [path] starts with a slash. */
    suspend inline fun <reified T : Any> getOrNull(path: String): T? =
        try {
            val response = http.get(environment.value.apiBaseUrl + path)
            if (response.status.isSuccess()) response.body<T>() else null
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
}

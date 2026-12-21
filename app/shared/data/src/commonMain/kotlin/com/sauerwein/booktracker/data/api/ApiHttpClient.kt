package com.sauerwein.booktracker.data.api

import com.sauerwein.booktracker.data.auth.AccessTokens
import com.sauerwein.booktracker.data.auth.installBearerAuth
import com.sauerwein.booktracker.data.config.CurrentEnvironment
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.Url
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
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

                // Without it OkHttp gives up after its own 10 s, and a slow search would end before the request timeout
                socketTimeoutMillis = 20_000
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

    /** [path] starts with a slash; [query] parameters are encoded here. */
    suspend inline fun <reified T : Any> get(
        path: String,
        query: Map<String, String> = emptyMap(),
    ): ApiResult<T> =
        call<T> {
            http.get(environment.value.apiBaseUrl + path) {
                url { query.forEach { (name, value) -> parameters.append(name, value) } }
            }
        }

    /** Sends [body] as JSON, or no body if it is null. [path] starts with a slash. */
    suspend inline fun <reified T : Any, reified B : Any> post(
        path: String,
        body: B? = null,
    ): ApiResult<T> =
        call<T> {
            http.post(environment.value.apiBaseUrl + path) {
                if (body != null) {
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
            }
        }

    @PublishedApi
    internal suspend inline fun <reified T : Any> call(send: () -> HttpResponse): ApiResult<T> =
        try {
            val response = send()
            if (response.status.isSuccess()) ApiResult.Success(response.body<T>()) else response.toHttpError()
        } catch (e: CancellationException) {
            throw e
        } catch (_: HttpRequestTimeoutException) {
            ApiResult.Failed
        } catch (_: SocketTimeoutException) {
            // An IOException too, but the server is slow, the connection is there
            ApiResult.Failed
        } catch (_: IOException) {
            ApiResult.NoConnection
        } catch (_: Exception) {
            ApiResult.Failed
        }

    @PublishedApi
    internal suspend fun HttpResponse.toHttpError(): ApiResult.HttpError {
        // Not every error has a ProblemDetail body, e.g. one from a proxy
        val problem =
            try {
                body<ProblemDto>()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }

        return ApiResult.HttpError(
            status = status.value,
            fieldErrors =
                problem
                    ?.errors
                    .orEmpty()
                    .map { it.field }
                    .toSet(),
        )
    }
}

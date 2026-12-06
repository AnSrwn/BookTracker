package com.sauerwein.booktracker.data.auth

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode

/**
 * Sends the access token with each request to [apiHost] and retries once with a fresh one after a
 * 401. Requests to other hosts, such as cover images, never get the token.
 */
internal fun HttpClientConfig<*>.installBearerAuth(
    tokens: AccessTokens,
    apiHost: () -> String,
) {
    install(
        createClientPlugin("BearerAuth") {
            on(Send) { request ->
                if (request.url.host != apiHost()) return@on proceed(request)

                val token = tokens.validAccessToken()
                if (token != null) request.headers[HttpHeaders.Authorization] = "Bearer $token"

                val call = proceed(request)
                if (token == null || call.response.status != HttpStatusCode.Unauthorized) return@on call

                val fresh = tokens.refreshAfterRejection(token) ?: return@on call

                request.headers[HttpHeaders.Authorization] = "Bearer $fresh"
                proceed(request)
            }
        },
    )
}

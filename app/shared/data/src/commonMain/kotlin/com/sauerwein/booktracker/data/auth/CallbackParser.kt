package com.sauerwein.booktracker.data.auth

import io.ktor.http.Url

internal sealed interface Callback {
    data class Code(
        val code: String,
    ) : Callback

    /** Keycloak reported an error, or the redirect does not belong to the request this app started. */
    data object Invalid : Callback
}

internal object CallbackParser {
    fun parse(
        uri: String,
        expectedRedirectUri: String,
        expectedState: String,
        expectedIssuer: String,
    ): Callback {
        val url = runCatching { Url(uri) }.getOrNull() ?: return Callback.Invalid
        val expected = Url(expectedRedirectUri)
        val sameTarget =
            url.protocol.name == expected.protocol.name &&
                url.host == expected.host &&
                url.encodedPath == expected.encodedPath

        val params = url.parameters
        val issuer = params["iss"]

        return when {
            !sameTarget -> Callback.Invalid

            params["state"] != expectedState -> Callback.Invalid

            // RFC 9207: Keycloak always names itself, so a missing or different issuer is a mix-up attack
            issuer != expectedIssuer -> Callback.Invalid

            params["error"] != null -> Callback.Invalid

            else -> params["code"]?.takeIf { it.isNotBlank() }?.let(Callback::Code) ?: Callback.Invalid
        }
    }
}

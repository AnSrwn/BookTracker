package com.sauerwein.booktracker.data.auth

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Who signed in, read from the ID token. The signature is not checked: the token comes straight from
 * Keycloak's token endpoint over TLS (OpenID Connect Core §3.1.3.7), so issuer, audience and expiry suffice.
 */
internal data class IdTokenClaims(
    val name: String?,
    val email: String,
) {
    companion object {
        fun parse(
            idToken: String,
            issuer: String,
            clientId: String,
            nowEpochSeconds: Long,
        ): IdTokenClaims? {
            val claims = payload(idToken) ?: return null
            if (claims.string("iss") != issuer || clientId !in claims.audience()) return null

            val expiresAt = claims.string("exp")?.toLongOrNull() ?: return null
            if (expiresAt + CLOCK_SKEW_SECONDS < nowEpochSeconds) return null

            val email = claims.string("email")?.takeIf { it.isNotBlank() } ?: return null

            return IdTokenClaims(name = claims.name(), email = email)
        }

        // The phone's clock may be off by a few minutes
        private const val CLOCK_SKEW_SECONDS = 300

        private fun payload(idToken: String): JsonObject? =
            runCatching {
                val part = idToken.split('.').getOrNull(1) ?: return null

                Json.parseToJsonElement(Base64Url.decode(part).decodeToString()).jsonObject
            }.getOrNull()

        private fun JsonObject.string(key: String): String? = (get(key) as? JsonPrimitive)?.contentOrNull

        private fun JsonObject.audience(): List<String> =
            when (val aud = get("aud")) {
                is JsonArray -> aud.mapNotNull { it.jsonPrimitive.contentOrNull }
                is JsonPrimitive -> listOfNotNull(aud.contentOrNull)
                else -> emptyList()
            }

        // Keycloak builds `name` from first and last name, which are optional in our realms
        private fun JsonObject.name(): String? =
            string("name")?.takeIf { it.isNotBlank() }
                ?: listOfNotNull(string("given_name"), string("family_name"))
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .takeIf { it.isNotBlank() }
    }
}

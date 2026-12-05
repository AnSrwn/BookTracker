package com.sauerwein.booktracker.data.auth

import io.ktor.http.URLBuilder

internal enum class Prompt(
    val value: String,
) {
    /** Always ask for the password, even if the browser still has a Keycloak cookie. */
    LOGIN("login"),

    /** Open the registration page (Keycloak 26.1+). */
    CREATE("create"),
}

internal object AuthorizationRequest {
    /** `offline_access` gives a refresh token that outlives the browser session (ADR-009). */
    const val SCOPE = "openid profile email offline_access"

    fun url(
        endpoints: KeycloakEndpoints,
        clientId: String,
        redirectUri: String,
        pkce: Pkce,
        state: String,
        prompt: Prompt,
        language: String,
    ): String =
        URLBuilder(endpoints.authorization)
            .apply {
                parameters.append("response_type", "code")
                parameters.append("client_id", clientId)
                parameters.append("redirect_uri", redirectUri)
                parameters.append("scope", SCOPE)
                parameters.append("state", state)
                parameters.append("code_challenge", pkce.challenge)
                parameters.append("code_challenge_method", "S256")
                parameters.append("prompt", prompt.value)
                parameters.append("ui_locales", loginLanguage(language))
            }.buildString()

    /** Keycloak's pages come in German and English only. */
    fun loginLanguage(deviceLanguage: String): String = if (deviceLanguage.lowercase() == "de") "de" else "en"
}

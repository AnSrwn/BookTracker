package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.data.config.AppEnvironment

/** Keycloak's fixed OpenID Connect paths below the realm URL; no discovery request needed. */
internal class KeycloakEndpoints(
    environment: AppEnvironment,
) {
    private val base = "${environment.issuerUrl}/protocol/openid-connect"

    val authorization = "$base/auth"
    val token = "$base/token"
    val revocation = "$base/revoke"
}

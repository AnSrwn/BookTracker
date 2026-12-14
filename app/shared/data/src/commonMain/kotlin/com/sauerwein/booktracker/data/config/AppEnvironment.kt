package com.sauerwein.booktracker.data.config

import com.sauerwein.booktracker.core.server.models.Server

/**
 * A backend the app talks to. Each has its own API and its own Keycloak realm, so tokens
 * and local data of one environment are never valid for the other.
 */
enum class AppEnvironment(
    val server: Server,
    val apiBaseUrl: String,
    val issuerUrl: String,
) {
    DEV(
        server = Server.DEV,
        apiBaseUrl = "https://api.dev.booktracker.sauerwein.me/api/v1",
        issuerUrl = "https://auth.booktracker.sauerwein.me/realms/booktracker-dev",
    ),
    PROD(
        server = Server.PROD,
        apiBaseUrl = "https://api.booktracker.sauerwein.me/api/v1",
        issuerUrl = "https://auth.booktracker.sauerwein.me/realms/booktracker",
    ),
    ;

    /** The public Keycloak client of the app, the same in both realms. */
    val clientId: String get() = "booktracker-app"

    companion object {
        fun of(server: Server): AppEnvironment = entries.first { it.server == server }
    }
}

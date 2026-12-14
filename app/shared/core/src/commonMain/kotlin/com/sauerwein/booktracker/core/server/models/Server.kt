package com.sauerwein.booktracker.core.server.models

/** A backend with its own Keycloak realm. Only dev builds can switch between them. */
enum class Server {
    DEV,
    PROD,
}

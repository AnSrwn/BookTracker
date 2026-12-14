package com.sauerwein.booktracker.core.auth.models

/** The Keycloak page to show. The browser returns once it opens a URL with [redirectScheme]. */
data class SignInRequest(
    val url: String,
    val redirectScheme: String,
)

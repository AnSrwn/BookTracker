package com.sauerwein.booktracker.data.platform

/**
 * Shows a Keycloak page in the system browser and returns the redirect to the app: an
 * `ASWebAuthenticationSession` on iOS, an Auth Tab on Android. Declared at start like [SecureStore].
 */
interface AuthBrowser {
    suspend fun open(
        url: String,
        redirectScheme: String,
    ): BrowserResult
}

sealed interface BrowserResult {
    data class Redirect(
        val uri: String,
    ) : BrowserResult

    data object Cancelled : BrowserResult

    /** No browser, or the platform refused to show it. */
    data object Failed : BrowserResult
}

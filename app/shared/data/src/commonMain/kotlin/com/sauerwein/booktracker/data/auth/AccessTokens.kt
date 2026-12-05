package com.sauerwein.booktracker.data.auth

internal interface AccessTokens {
    /**
     * Refreshed when less than a minute is left. If Keycloak cannot be reached, the current token while
     * it has not expired. Null when signed out.
     */
    suspend fun validAccessToken(): String?

    /**
     * The backend answered 401 for [rejected]. Returns a newer token, refreshing only if no other
     * caller has done so already; null when that is not possible.
     */
    suspend fun refreshAfterRejection(rejected: String): String?
}

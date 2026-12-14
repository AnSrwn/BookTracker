package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.core.auth.models.Account
import com.sauerwein.booktracker.data.config.AppEnvironment
import kotlinx.serialization.Serializable

@Serializable
internal data class StoredSession(
    val environment: AppEnvironment,
    val refreshToken: String,
    val accessToken: String,
    /** Epoch seconds. */
    val accessTokenExpiresAt: Long,
    val name: String?,
    val email: String,
) {
    val account: Account get() = Account(name = name, email = email)
}

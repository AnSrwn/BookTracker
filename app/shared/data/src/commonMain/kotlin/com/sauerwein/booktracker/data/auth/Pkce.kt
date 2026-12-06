package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.data.platform.secureRandomBytes
import com.sauerwein.booktracker.data.platform.sha256

/** Proof Key for Code Exchange (RFC 7636) with the S256 method. */
internal class Pkce(
    val verifier: String,
) {
    val challenge: String = Base64Url.encode(sha256(verifier.encodeToByteArray()))

    companion object {
        // 32 bytes give a 43 character verifier, the minimum length RFC 7636 allows
        fun create(): Pkce = Pkce(Base64Url.encode(secureRandomBytes(32)))
    }
}

/** The `state` parameter: ties the redirect to the request this app started. */
internal fun randomState(): String = Base64Url.encode(secureRandomBytes(16))

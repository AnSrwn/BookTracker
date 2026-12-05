package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.data.config.AppEnvironment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IdTokenClaimsTest {
    private val issuer = AppEnvironment.DEV.issuerUrl

    private val now = 1_000_000L

    private fun parse(token: String) = IdTokenClaims.parse(token, issuer, "booktracker-app", now)

    @Test
    fun readsNameAndEmail() {
        assertEquals(IdTokenClaims("Jamie Reader", "jamie@example.com"), parse(idToken()))
    }

    @Test
    fun aUserWithoutANameHasOnlyTheEmail() {
        assertEquals(IdTokenClaims(null, "jamie@example.com"), parse(idToken(name = null)))
    }

    @Test
    fun anotherIssuerOrAudienceIsRejected() {
        assertNull(parse(idToken(issuer = AppEnvironment.PROD.issuerUrl)))
        assertNull(parse(idToken(audience = "account")))
    }

    @Test
    fun anExpiredTokenIsRejected() {
        assertNull(parse(idToken(expiresAt = now - 301)))
    }

    @Test
    fun aClockAFewMinutesAheadStillAccepts() {
        assertEquals(IdTokenClaims("Jamie Reader", "jamie@example.com"), parse(idToken(expiresAt = now - 299)))
    }

    @Test
    fun aTokenWithoutExpiryIsRejected() {
        assertNull(parse(idToken(expiresAt = null)))
    }

    @Test
    fun garbageIsRejected() {
        assertNull(parse("not-a-jwt"))
    }
}

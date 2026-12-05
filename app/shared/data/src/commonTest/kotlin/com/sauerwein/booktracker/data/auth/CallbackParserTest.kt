package com.sauerwein.booktracker.data.auth

import kotlin.test.Test
import kotlin.test.assertEquals

class CallbackParserTest {
    private val redirect = "booktracker-dev://auth/callback"
    private val issuer = "https://auth.booktracker.sauerwein.me/realms/booktracker-dev"

    private fun parse(uri: String) = CallbackParser.parse(uri, redirect, expectedState = "state-1", expectedIssuer = issuer)

    @Test
    fun returnsTheCode() {
        assertEquals(Callback.Code("abc"), parse("$redirect?state=state-1&session_state=x&iss=$issuer&code=abc"))
    }

    @Test
    fun aWrongStateIsRejected() {
        assertEquals(Callback.Invalid, parse("$redirect?state=other&iss=$issuer&code=abc"))
    }

    @Test
    fun aMissingStateIsRejected() {
        assertEquals(Callback.Invalid, parse("$redirect?iss=$issuer&code=abc"))
    }

    @Test
    fun anErrorFromKeycloakIsRejected() {
        assertEquals(Callback.Invalid, parse("$redirect?state=state-1&iss=$issuer&error=access_denied"))
    }

    @Test
    fun aMissingCodeIsRejected() {
        assertEquals(Callback.Invalid, parse("$redirect?state=state-1&iss=$issuer"))
    }

    @Test
    fun anotherIssuerIsRejected() {
        assertEquals(Callback.Invalid, parse("$redirect?state=state-1&code=abc&iss=https://evil.example"))
    }

    @Test
    fun aMissingIssuerIsRejected() {
        assertEquals(Callback.Invalid, parse("$redirect?state=state-1&code=abc"))
    }

    @Test
    fun anotherRedirectIsRejected() {
        assertEquals(Callback.Invalid, parse("booktracker://auth/callback?state=state-1&iss=$issuer&code=abc"))
        assertEquals(Callback.Invalid, parse("booktracker-dev://auth/logout?state=state-1&iss=$issuer&code=abc"))
    }
}

package com.sauerwein.booktracker.data.auth

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class PkceTest {
    @Test
    fun theChallengeMatchesTheExampleOfRfc7636() {
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", Pkce("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk").challenge)
    }

    @Test
    fun aNewVerifierIsRandomAnd43CharactersLong() {
        val first = Pkce.create().verifier
        assertEquals(43, first.length)
        assertNotEquals(first, Pkce.create().verifier)
    }
}

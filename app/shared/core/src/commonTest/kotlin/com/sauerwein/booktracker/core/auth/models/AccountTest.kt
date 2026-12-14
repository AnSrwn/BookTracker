package com.sauerwein.booktracker.core.auth.models

import kotlin.test.Test
import kotlin.test.assertEquals

class AccountTest {
    @Test
    fun initialsTakeTheFirstAndLastWordOfTheName() {
        assertEquals("JR", Account(name = "Jamie Lee Reader", email = "jamie@example.com").initials)
    }

    @Test
    fun aSingleNameGivesOneLetter() {
        assertEquals("J", Account(name = "jamie", email = "jamie@example.com").initials)
    }

    @Test
    fun withoutANameTheEmailGivesTheLetter() {
        assertEquals("J", Account(name = null, email = "jamie@example.com").initials)
        assertEquals("J", Account(name = "  ", email = "jamie@example.com").initials)
    }
}

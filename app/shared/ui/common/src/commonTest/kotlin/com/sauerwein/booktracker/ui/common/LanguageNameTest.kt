package com.sauerwein.booktracker.ui.common

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LanguageNameTest {
    @Test
    fun theNameIsInTheLanguageOfTheApp() {
        assertEquals("German", languageName("de", displayLanguage = "en"))
        assertEquals("Deutsch", languageName("de", displayLanguage = "de"))
    }

    @Test
    fun anUnknownCodeStaysAsItIs() {
        assertEquals("xx", languageName("xx", displayLanguage = "en"))
    }

    @Test
    fun theLanguageCodesHaveTwoLettersAndIncludeTheCommonOnes() {
        val codes = languageCodes()

        assertTrue(codes.containsAll(listOf("de", "en", "fr", "pt")))
        assertTrue(codes.all { it.length == 2 })
    }
}

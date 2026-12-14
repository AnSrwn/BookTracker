package com.sauerwein.booktracker.ui.common

import kotlin.test.Test
import kotlin.test.assertEquals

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
}

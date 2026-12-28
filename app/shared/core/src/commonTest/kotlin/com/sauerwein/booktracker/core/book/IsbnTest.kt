package com.sauerwein.booktracker.core.book

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IsbnTest {
    @Test
    fun acceptsIsbn13AndIsbn10WithOrWithoutDashes() {
        assertTrue(isValidIsbn("9783161484100"))
        assertTrue(isValidIsbn("978-3-16-148410-0"))
        assertTrue(isValidIsbn("3-16-148410-X"))
        assertTrue(isValidIsbn("0 306 40615 2"))
        assertTrue(isValidIsbn("979-10-90636-07-1"))
    }

    @Test
    fun rejectsAWrongCheckDigitAndText() {
        assertFalse(isValidIsbn("9783161484101"))
        assertFalse(isValidIsbn("3-16-148410-1"))
        assertFalse(isValidIsbn("Steppenwolf"))
        assertFalse(isValidIsbn("12345"))
        assertFalse(isValidIsbn(""))
    }

    @Test
    fun rejectsWhatTheBackendRejects() {
        // A valid EAN-13 of a product that is not a book
        assertFalse(isValidIsbn("4006381333931"))
        // Arabic-Indic digits of 9783161484100
        assertFalse(isValidIsbn("٩٧٨٣١٦١٤٨٤١٠٠"))
    }
}

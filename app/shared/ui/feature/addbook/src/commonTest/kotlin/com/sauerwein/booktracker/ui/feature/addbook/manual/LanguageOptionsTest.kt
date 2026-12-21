package com.sauerwein.booktracker.ui.feature.addbook.manual

import com.sauerwein.booktracker.ui.designsystem.component.PickerOption
import kotlin.test.Test
import kotlin.test.assertEquals

class LanguageOptionsTest {
    private val names = mapOf("de" to "German", "en" to "English", "fr" to "French", "pt" to "Portuguese", "ar" to "Arabic")

    @Test
    fun notSetComesFirstThenGermanAndEnglishThenTheRestByName() {
        val options = languageOptions(listOf("pt", "fr", "en", "ar", "de"), notSet = "Not set") { names.getValue(it) }

        val expected =
            listOf(
                PickerOption("", "Not set"),
                PickerOption("de", "German"),
                PickerOption("en", "English"),
                PickerOption("ar", "Arabic"),
                PickerOption("fr", "French"),
                PickerOption("pt", "Portuguese"),
            )
        assertEquals(expected, options)
    }
}

package com.sauerwein.booktracker.ui.designsystem.component

import kotlin.test.Test
import kotlin.test.assertEquals

class PickerSheetTest {
    private val options =
        listOf(
            PickerOption("", "Not set"),
            PickerOption("de", "German"),
            PickerOption("en", "English"),
            PickerOption("pt", "Portuguese"),
        )

    @Test
    fun anEmptySearchShowsEveryOptionInItsOrder() {
        assertEquals(options, filterPickerOptions(options, "  "))
    }

    @Test
    fun theSearchIgnoresCaseAndFindsPartsOfTheLabel() {
        assertEquals(listOf(PickerOption("pt", "Portuguese")), filterPickerOptions(options, "PORT"))
        assertEquals(options.take(3), filterPickerOptions(options, "n"))
        assertEquals(listOf(PickerOption("", "Not set")), filterPickerOptions(options, "not se"))
    }
}

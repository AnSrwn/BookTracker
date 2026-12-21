package com.sauerwein.booktracker.ui.feature.addbook.manual

import com.sauerwein.booktracker.ui.designsystem.component.PickerOption

/** Most books here are German or English, so those two come first after "Not set"; the rest by name. */
internal fun languageOptions(
    codes: List<String>,
    notSet: String,
    nameOf: (String) -> String,
): List<PickerOption> {
    val first = PINNED.filter { it in codes }
    val rest =
        codes
            .filterNot { it in PINNED }
            .map { PickerOption(it, nameOf(it)) }
            .sortedBy { it.label.lowercase() }

    return listOf(PickerOption("", notSet)) + first.map { PickerOption(it, nameOf(it)) } + rest
}

private val PINNED = listOf("de", "en")

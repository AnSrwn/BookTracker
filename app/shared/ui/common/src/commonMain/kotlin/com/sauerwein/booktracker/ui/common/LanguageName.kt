package com.sauerwein.booktracker.ui.common

/** Name of the language [code] (`de`) in the language [displayLanguage] (`en`): "German". An unknown code stays as it is. */
expect fun languageName(
    code: String,
    displayLanguage: String,
): String

/** The two-letter language codes (ISO 639-1) the platform knows, such as `de`. */
expect fun languageCodes(): List<String>

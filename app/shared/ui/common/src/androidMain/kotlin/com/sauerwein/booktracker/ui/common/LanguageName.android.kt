package com.sauerwein.booktracker.ui.common

import java.util.Locale

actual fun languageName(
    code: String,
    displayLanguage: String,
): String =
    Locale
        .forLanguageTag(code)
        .getDisplayLanguage(Locale.forLanguageTag(displayLanguage))
        .ifEmpty { code }

actual fun languageCodes(): List<String> = Locale.getISOLanguages().filter { it.length == 2 }

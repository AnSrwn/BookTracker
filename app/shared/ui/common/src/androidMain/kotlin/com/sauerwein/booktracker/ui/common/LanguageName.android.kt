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

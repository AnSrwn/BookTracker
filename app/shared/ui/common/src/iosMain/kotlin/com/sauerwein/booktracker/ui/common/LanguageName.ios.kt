package com.sauerwein.booktracker.ui.common

import platform.Foundation.ISOLanguageCodes
import platform.Foundation.NSLocale
import platform.Foundation.localizedStringForLanguageCode

actual fun languageName(
    code: String,
    displayLanguage: String,
): String = NSLocale(localeIdentifier = displayLanguage).localizedStringForLanguageCode(code) ?: code

actual fun languageCodes(): List<String> = NSLocale.ISOLanguageCodes.filterIsInstance<String>().filter { it.length == 2 }

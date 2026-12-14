package com.sauerwein.booktracker.ui.common

import platform.Foundation.NSLocale
import platform.Foundation.localizedStringForLanguageCode

actual fun languageName(
    code: String,
    displayLanguage: String,
): String = NSLocale(localeIdentifier = displayLanguage).localizedStringForLanguageCode(code) ?: code

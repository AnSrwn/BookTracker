package com.sauerwein.booktracker.core.book

/**
 * Lower case, with accented Latin letters as their base letter: "Ärger" becomes "arger". Common
 * Kotlin has no locale-aware comparison, and plain order would put "Ä" after "Z".
 */
internal fun String.foldForComparison(): String {
    val folded = StringBuilder(length)

    for (char in lowercase()) {
        // A letter can also come as base letter plus separate accent
        if (char in COMBINING_ACCENTS) continue

        val base = BASE_LETTERS[char]
        if (base == null) folded.append(char) else folded.append(base)
    }

    return folded.toString()
}

/** Like [foldForComparison], but with German umlauts written out: "Bär" becomes "baer". */
internal fun String.foldWithUmlautsWrittenOut(): String =
    UMLAUTS
        .fold(lowercase()) { text, (umlaut, letters) -> text.replace(umlaut, letters) }
        .foldForComparison()

// Each umlaut as one character and as base letter plus separate accent
private val UMLAUTS =
    listOf(
        "\u00E4" to "ae",
        "a\u0308" to "ae",
        "\u00F6" to "oe",
        "o\u0308" to "oe",
        "\u00FC" to "ue",
        "u\u0308" to "ue",
    )

private val COMBINING_ACCENTS = '̀'..'ͯ'

private val BASE_LETTERS: Map<Char, String> =
    buildMap {
        mapOf(
            "a" to "àáâãäåāăą",
            "ae" to "æ",
            "c" to "çćĉċč",
            "d" to "ďđð",
            "e" to "èéêëēĕėęě",
            "g" to "ĝğġģ",
            "h" to "ĥħ",
            "i" to "ìíîïĩīĭįı",
            "j" to "ĵ",
            "k" to "ķ",
            "l" to "ĺļľŀł",
            "n" to "ñńņňŋ",
            "o" to "òóôõöøōŏő",
            "oe" to "œ",
            "r" to "ŕŗř",
            "s" to "śŝşšș",
            "ss" to "ß",
            "t" to "ţťŧț",
            "th" to "þ",
            "u" to "ùúûüũūŭůűų",
            "w" to "ŵ",
            "y" to "ýÿŷ",
            "z" to "źżž",
        ).forEach { (base, accented) -> accented.forEach { put(it, base) } }
    }

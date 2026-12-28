package com.sauerwein.booktracker.core.book

/** True for an ISBN-10 or ISBN-13 with a correct check digit, by the backend's rules. Dashes and whitespace are ignored. */
fun isValidIsbn(text: String): Boolean {
    val compact = text.filterNot { it == '-' || it.isWhitespace() }

    return when (compact.length) {
        10 -> isValidIsbn10(compact)
        13 -> isValidIsbn13(compact)
        else -> false
    }
}

private fun isValidIsbn10(isbn: String): Boolean {
    if (!isbn.take(9).all(::isAsciiDigit)) return false

    val last = isbn.last()
    val checkValue =
        when {
            isAsciiDigit(last) -> last.digitToInt()
            last == 'X' || last == 'x' -> 10
            else -> return false
        }

    val sum = isbn.take(9).mapIndexed { index, digit -> (10 - index) * digit.digitToInt() }.sum() + checkValue
    return sum % 11 == 0
}

private fun isValidIsbn13(isbn: String): Boolean {
    // Other EAN-13 codes, e.g. of a toy, have a valid check digit too
    if (!isbn.all(::isAsciiDigit) || !(isbn.startsWith("978") || isbn.startsWith("979"))) return false

    val sum = isbn.mapIndexed { index, digit -> digit.digitToInt() * if (index % 2 == 0) 1 else 3 }.sum()
    return sum % 10 == 0
}

/** [Char.isDigit] also takes digits of other scripts, which the backend rejects. */
private fun isAsciiDigit(char: Char) = char in '0'..'9'

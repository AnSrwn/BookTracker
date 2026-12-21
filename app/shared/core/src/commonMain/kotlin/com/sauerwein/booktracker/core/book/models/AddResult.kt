package com.sauerwein.booktracker.core.book.models

/** Result of adding a catalog book to the shelf. */
sealed interface AddResult {
    data class Added(
        val book: Book,
    ) : AddResult

    data object AlreadyOnShelf : AddResult

    /** The catalog can't add this book. The user may enter it by hand. */
    data object NotAddable : AddResult

    data object NoConnection : AddResult

    data object Failed : AddResult
}

/** Result of creating a private book. */
sealed interface SaveResult {
    data class Saved(
        val book: Book,
    ) : SaveResult

    data class Invalid(
        val fields: Set<BookField>,
    ) : SaveResult

    data object NoConnection : SaveResult

    data object Failed : SaveResult
}

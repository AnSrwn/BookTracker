package com.sauerwein.booktracker.core.book.models

data class Book(
    val id: BookId,
    val kind: BookKind,
    val title: String,
    /** Empty for works without an author, such as a dictionary. */
    val authors: List<String> = emptyList(),
    val publisher: String? = null,
    val publicationYear: Int? = null,
    val pageCount: Int? = null,
    /** Language code such as `de`. */
    val language: String? = null,
    val isbn: String? = null,
    val coverUrl: String? = null,
)

enum class BookKind {
    /** Shared by all users. */
    CATALOG,

    /** Only its owner sees it. */
    PRIVATE,
}

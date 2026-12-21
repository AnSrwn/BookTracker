package com.sauerwein.booktracker.core.book.models

/** The data of a new private book. Only [title] is required. */
data class PrivateBookDraft(
    val title: String,
    val authors: List<String> = emptyList(),
    val publisher: String? = null,
    val isbn: String? = null,
    val publicationYear: Int? = null,
    val pageCount: Int? = null,
    /** Language code such as `de`. */
    val language: String? = null,
)

/** A field of [PrivateBookDraft] that the backend can reject. */
enum class BookField {
    TITLE,
    AUTHORS,
    PUBLISHER,
    ISBN,
    PUBLICATION_YEAR,
    PAGE_COUNT,
    LANGUAGE,
}

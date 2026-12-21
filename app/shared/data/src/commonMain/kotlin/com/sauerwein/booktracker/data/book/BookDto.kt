package com.sauerwein.booktracker.data.book

import kotlinx.serialization.Serializable

/** A book as the backend sends it, in the list and as a single book. */
@Serializable
internal data class BookDto(
    val id: String,
    val kind: String,
    val title: String,
    val authors: List<String> = emptyList(),
    val publisher: String? = null,
    val isbn: String? = null,
    val publicationYear: Int? = null,
    val pageCount: Int? = null,
    val coverUrl: String? = null,
    val language: String? = null,
)

/** The body of `POST /books/private`. Only [title] is required. */
@Serializable
internal data class CreatePrivateBookDto(
    val title: String,
    val authors: List<String>? = null,
    val publisher: String? = null,
    val isbn: String? = null,
    val publicationYear: Int? = null,
    val pageCount: Int? = null,
    val language: String? = null,
)

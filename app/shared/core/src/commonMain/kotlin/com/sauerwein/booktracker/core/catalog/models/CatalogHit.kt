package com.sauerwein.booktracker.core.catalog.models

import com.sauerwein.booktracker.core.book.models.BookKind

/** A book found by the catalog search. It is not on the shelf by being found. */
data class CatalogHit(
    /** Opaque, passed back unchanged. Null: the hit can't be added. */
    val id: String?,
    /** [BookKind.PRIVATE]: one of the user's own books. Null: the hit can't be added. */
    val kind: BookKind?,
    val title: String,
    val authors: List<String> = emptyList(),
    val publisher: String? = null,
    val isbn: String? = null,
    val publicationYear: Int? = null,
    val pageCount: Int? = null,
    val coverUrl: String? = null,
    /** Language code such as `de`. */
    val language: String? = null,
)

sealed interface SearchResult {
    /** Empty if nothing was found. */
    data class Found(
        val hits: List<CatalogHit>,
    ) : SearchResult

    data object NoConnection : SearchResult

    data object Failed : SearchResult
}

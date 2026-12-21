package com.sauerwein.booktracker.data.catalog

import kotlinx.serialization.Serializable

/** A search hit as the backend sends it. */
@Serializable
internal data class CatalogHitDto(
    val id: String? = null,
    val kind: String? = null,
    val title: String,
    val authors: List<String> = emptyList(),
    val publisher: String? = null,
    val isbn: String? = null,
    val publicationYear: Int? = null,
    val pageCount: Int? = null,
    val coverUrl: String? = null,
    val language: String? = null,
)

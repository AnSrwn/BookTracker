package com.sauerwein.booktracker.core.catalog

import com.sauerwein.booktracker.core.catalog.models.SearchResult

/** Finds books in the shared catalog. Nothing is stored on the device. */
interface CatalogRepository {
    /** Title, author or ISBN; the backend tells them apart. */
    suspend fun search(query: String): SearchResult
}

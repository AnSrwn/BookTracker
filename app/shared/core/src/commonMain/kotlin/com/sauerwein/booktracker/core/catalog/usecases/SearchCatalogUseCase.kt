package com.sauerwein.booktracker.core.catalog.usecases

import com.sauerwein.booktracker.core.catalog.CatalogRepository
import com.sauerwein.booktracker.core.catalog.models.SearchResult
import org.koin.core.annotation.Factory

@Factory
class SearchCatalogUseCase(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(query: String): SearchResult = repository.search(query.trim())
}

package com.sauerwein.booktracker.data.catalog

import com.sauerwein.booktracker.core.catalog.CatalogRepository
import com.sauerwein.booktracker.core.catalog.models.SearchResult
import com.sauerwein.booktracker.data.api.ApiResult
import org.koin.core.annotation.Singleton

@Singleton
internal class ApiCatalogRepository(
    private val api: CatalogApi,
) : CatalogRepository {
    override suspend fun search(query: String): SearchResult =
        when (val result = api.search(query)) {
            is ApiResult.Success -> SearchResult.Found(result.body.map { it.toHit() })
            ApiResult.NoConnection -> SearchResult.NoConnection
            is ApiResult.HttpError, ApiResult.Failed -> SearchResult.Failed
        }
}

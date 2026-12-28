package com.sauerwein.booktracker.data.catalog

import com.sauerwein.booktracker.data.api.ApiHttpClient
import com.sauerwein.booktracker.data.api.ApiResult
import org.koin.core.annotation.Singleton

@Singleton
internal class CatalogApi(
    private val client: ApiHttpClient,
) {
    suspend fun search(query: String): ApiResult<List<CatalogHitDto>> = client.get("/catalog/search", mapOf("query" to query))
}

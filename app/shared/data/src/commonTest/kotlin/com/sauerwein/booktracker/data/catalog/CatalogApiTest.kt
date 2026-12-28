package com.sauerwein.booktracker.data.catalog

import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.catalog.models.CatalogHit
import com.sauerwein.booktracker.core.catalog.models.SearchResult
import com.sauerwein.booktracker.data.api.ApiHttpClient
import com.sauerwein.booktracker.data.auth.AccessTokens
import com.sauerwein.booktracker.data.auth.FakeSettingsStore
import com.sauerwein.booktracker.data.auth.respondJson
import com.sauerwein.booktracker.data.config.AppFlavor
import com.sauerwein.booktracker.data.config.CurrentEnvironment
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respondError
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

class CatalogApiTest {
    @Test
    fun readsTheHits() =
        runTest {
            val json =
                """
                [{"id":"h2.abc.def","kind":"CATALOG","title":"Der Steppenwolf","authors":["Hermann Hesse"],"publisher":"Suhrkamp",
                "isbn":"9783518366752","publicationYear":1974,"pageCount":288,"coverUrl":"https://covers.example/1.jpg","language":"de"},
                {"id":"p1","kind":"PRIVATE","title":"Steppenwolf notes","authors":[]},
                {"id":null,"kind":null,"title":"Steppenwolf","authors":[]}]
                """.trimIndent()

            val expected =
                listOf(
                    CatalogHit(
                        id = "h2.abc.def",
                        kind = BookKind.CATALOG,
                        title = "Der Steppenwolf",
                        authors = listOf("Hermann Hesse"),
                        publisher = "Suhrkamp",
                        isbn = "9783518366752",
                        publicationYear = 1974,
                        pageCount = 288,
                        coverUrl = "https://covers.example/1.jpg",
                        language = "de",
                    ),
                    CatalogHit(id = "p1", kind = BookKind.PRIVATE, title = "Steppenwolf notes"),
                    CatalogHit(id = null, kind = null, title = "Steppenwolf"),
                )
            assertEquals(SearchResult.Found(expected), repository { respondJson(json) }.search("Steppenwolf"))
        }

    @Test
    fun sendsTheQueryEncoded() =
        runTest {
            var url = ""
            repository { request ->
                url = request.url.toString()
                respondJson("[]")
            }.search("Hesse & Mann")

            assertEquals("https://api.dev.booktracker.sauerwein.me/api/v1/catalog/search?query=Hesse+%26+Mann", url)
        }

    @Test
    fun aMissingConnectionIsToldApartFromOtherFailures() =
        runTest {
            assertEquals(SearchResult.NoConnection, repository { throw IOException("offline") }.search("x"))
            assertEquals(SearchResult.Failed, repository { throw HttpRequestTimeoutException("url", 20_000) }.search("x"))
            // A slow server, not a missing connection
            assertEquals(SearchResult.Failed, repository { throw SocketTimeoutException("read timed out") }.search("x"))
            assertEquals(SearchResult.Failed, repository { respondError(HttpStatusCode.ServiceUnavailable) }.search("x"))
            assertEquals(SearchResult.Failed, repository { respondJson("""{"not":"a list"}""") }.search("x"))
        }

    private fun repository(handler: MockRequestHandler): ApiCatalogRepository {
        val tokens =
            object : AccessTokens {
                override suspend fun validAccessToken() = "token"

                override suspend fun refreshAfterRejection(rejected: String): String? = null
            }
        val client = ApiHttpClient(MockEngine(handler), tokens, CurrentEnvironment(AppFlavor.DEV, FakeSettingsStore()))

        return ApiCatalogRepository(CatalogApi(client))
    }
}

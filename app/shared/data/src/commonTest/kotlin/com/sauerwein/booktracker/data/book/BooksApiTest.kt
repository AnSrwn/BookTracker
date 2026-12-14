package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.data.auth.respondJson
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BooksApiTest {
    @Test
    fun readsAllFields() =
        runTest {
            val json =
                """
                [{"id":"b1","kind":"PRIVATE","title":"Der Steppenwolf","authors":["Hermann Hesse"],"publisher":"Suhrkamp",
                "isbn":"9783161484100","publicationYear":1974,"pageCount":288,"coverUrl":"https://covers.example/1.jpg",
                "language":"de","createdAt":"2026-12-01T10:00:00Z","updatedAt":"2026-12-01T10:00:00Z","someNewField":1}]
                """.trimIndent()

            val books = booksApi { respondJson(json) }.books()

            val expected =
                BookDto(
                    id = "b1",
                    kind = "PRIVATE",
                    title = "Der Steppenwolf",
                    authors = listOf("Hermann Hesse"),
                    publisher = "Suhrkamp",
                    isbn = "9783161484100",
                    publicationYear = 1974,
                    pageCount = 288,
                    coverUrl = "https://covers.example/1.jpg",
                    language = "de",
                )
            assertEquals(listOf(expected), books)
        }

    @Test
    fun missingAndNullFieldsAreNull() =
        runTest {
            val json = """[{"id":"b1","kind":"CATALOG","title":"Duden","authors":[],"publisher":null}]"""

            assertEquals(listOf(BookDto("b1", "CATALOG", "Duden")), booksApi { respondJson(json) }.books())
        }

    @Test
    fun callsTheCurrentServerWithTheToken() =
        runTest {
            val calls = mutableListOf<Pair<String, String?>>()
            val api =
                booksApi { request ->
                    calls += request.url.toString() to request.headers[HttpHeaders.Authorization]
                    respondJson(if (request.url.encodedPath.endsWith("/books")) "[]" else bookJson("b1"))
                }

            api.books()
            api.book(BookId("b1"))

            val base = "https://api.dev.booktracker.sauerwein.me/api/v1"
            assertEquals(listOf<Pair<String, String?>>("$base/books" to "Bearer token", "$base/books/b1" to "Bearer token"), calls)
        }

    @Test
    fun everyFailureIsNull() =
        runTest {
            assertNull(booksApi { respondError(HttpStatusCode.InternalServerError) }.books())
            assertNull(booksApi { respondError(HttpStatusCode.NotFound) }.book(BookId("b1")))
            assertNull(booksApi { throw IOException("offline") }.books())
            assertNull(booksApi { respondJson("""{"not":"a list"}""") }.books())
        }
}

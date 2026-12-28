package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.data.api.ApiHttpClient
import com.sauerwein.booktracker.data.api.ApiResult
import io.ktor.http.encodeURLPathPart
import org.koin.core.annotation.Singleton

@Singleton
internal class BooksApi(
    private val client: ApiHttpClient,
) {
    /** All books of the user, newest added first. Null means the call failed. */
    suspend fun books(): List<BookDto>? = client.getOrNull("/books")

    /** Null means the call failed. */
    suspend fun book(id: BookId): BookDto? = client.getOrNull("/books/${id.value}")

    /** [hitId] is a UUID or a signed hit id; the signed one may hold characters a path must encode. */
    suspend fun addCatalogBook(hitId: String): ApiResult<BookDto> =
        client.post<BookDto, Unit>("/books/catalog/${hitId.encodeURLPathPart()}")

    suspend fun createPrivateBook(book: CreatePrivateBookDto): ApiResult<BookDto> = client.post("/books/private", book)
}

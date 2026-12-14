package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.data.api.ApiHttpClient
import org.koin.core.annotation.Singleton

/** Null means the call failed. */
@Singleton
internal class BooksApi(
    private val client: ApiHttpClient,
) {
    /** All books of the user, newest added first. */
    suspend fun books(): List<BookDto>? = client.getOrNull("/books")

    suspend fun book(id: BookId): BookDto? = client.getOrNull("/books/${id.value}")
}

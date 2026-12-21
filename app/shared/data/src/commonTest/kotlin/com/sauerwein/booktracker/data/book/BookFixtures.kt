package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.data.api.ApiHttpClient
import com.sauerwein.booktracker.data.auth.AccessTokens
import com.sauerwein.booktracker.data.auth.FakeSettingsStore
import com.sauerwein.booktracker.data.config.AppFlavor
import com.sauerwein.booktracker.data.config.CurrentEnvironment
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** Keeps the rows in memory. The functions with a body in [BookDao] run as they are. */
internal class FakeBookDao : BookDao {
    val books = MutableStateFlow<Map<String, BookEntity>>(emptyMap())
    val shelf = MutableStateFlow<ShelfEntity?>(null)

    var failWrites = false
    var failReads = false
    var failDeletes = false

    override fun observeShelf(): Flow<ShelfWithBooks?> =
        // Reversed, because the database promises no order for the books
        combine(shelf, books) { shelf, books ->
            check(!failReads) { "Damaged file" }
            shelf?.let { ShelfWithBooks(it, books.values.reversed()) }
        }

    override fun observeBook(id: String): Flow<BookEntity?> =
        books.map {
            check(!failReads) { "Damaged file" }
            it[id]
        }

    override suspend fun findShelf(): ShelfEntity? = shelf.value

    override suspend fun findBook(id: String): BookEntity? = books.value[id]

    override suspend fun findFirstPosition(): Int? = books.value.values.minOfOrNull { it.position }

    override suspend fun saveShelf(shelf: ShelfEntity) {
        check(!failWrites) { "Disk full" }
        this.shelf.value = shelf
    }

    override suspend fun saveBooks(books: List<BookEntity>) {
        check(!failWrites) { "Disk full" }
        this.books.value += books.associateBy { it.id }
    }

    override suspend fun deleteShelf() {
        check(!failDeletes) { "Damaged file" }
        shelf.value = null
    }

    override suspend fun deleteBooks() {
        check(!failDeletes) { "Damaged file" }
        books.value = emptyMap()
    }
}

/** Starts with [first]; each [recreate] moves on to a new, empty [FakeBookDao]. */
internal class FakeBookDaoProvider(
    first: FakeBookDao,
) : BookDaoProvider {
    override val dao = MutableStateFlow<BookDao>(first)

    /** The new database is broken too. */
    var failAfterRecreate = false

    override suspend fun recreate() {
        dao.value = FakeBookDao().also { it.failDeletes = failAfterRecreate }
    }
}

internal fun booksApi(handler: MockRequestHandler): BooksApi {
    val tokens =
        object : AccessTokens {
            override suspend fun validAccessToken() = "token"

            override suspend fun refreshAfterRejection(rejected: String): String? = null
        }

    return BooksApi(ApiHttpClient(MockEngine(handler), tokens, CurrentEnvironment(AppFlavor.DEV, FakeSettingsStore())))
}

internal fun bookJson(
    id: String,
    title: String = "Title $id",
    kind: String = "CATALOG",
): String = """{"id":"$id","kind":"$kind","title":"$title","authors":[],"createdAt":"2026-12-01T10:00:00Z"}"""

internal fun entity(
    id: String,
    position: Int = 0,
    title: String = "Title $id",
) = BookDto(id, "CATALOG", title).toEntity(position)

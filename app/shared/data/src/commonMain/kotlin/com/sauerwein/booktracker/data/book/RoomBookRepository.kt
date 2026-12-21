package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.AddResult
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookField
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.PrivateBookDraft
import com.sauerwein.booktracker.core.book.models.RefreshState
import com.sauerwein.booktracker.core.book.models.SaveResult
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder
import com.sauerwein.booktracker.data.ApplicationScope
import com.sauerwein.booktracker.data.api.ApiResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Singleton

@Singleton
internal class RoomBookRepository(
    private val local: BookLocalDataSource,
    private val api: BooksApi,
    private val scope: ApplicationScope,
) : BookRepository {
    private val mutex = Mutex()

    private var inFlight: InFlightRefresh? = null

    /** Added on this device while a refresh ran. Its answer can be older than the add and would drop them. */
    private val addedDuringRefresh = mutableListOf<AddedBook>()

    override val shelf: Flow<Shelf> = local.observeShelf().map { it?.toShelf() ?: Shelf() }.distinctUntilChanged()

    override val refreshState: StateFlow<RefreshState> get() = local.refreshState

    override fun book(id: BookId): Flow<Book?> = local.observeBook(id.value).map { it?.toBook() }.distinctUntilChanged()

    override suspend fun refresh(): Boolean = startOrJoinRefresh().await()

    override suspend fun refreshBook(id: BookId) {
        val generation = local.currentGeneration()
        val book = api.book(id) ?: return

        tryToWrite(generation) { updateBook(book.toEntity(position = 0)) }
    }

    override suspend fun setSortOrder(order: SortOrder) {
        tryToWrite(local.currentGeneration()) { saveSortOrder(order.name) }
    }

    override suspend fun addCatalogBook(hitId: String): AddResult {
        val generation = local.currentGeneration()

        return when (val result = api.addCatalogBook(hitId)) {
            is ApiResult.Success -> {
                val book = result.body.toEntity(position = 0)
                storeAdded(generation, book)
                AddResult.Added(book.toBook())
            }

            is ApiResult.HttpError -> {
                when (result.status) {
                    HTTP_NOT_FOUND -> {
                        AddResult.NotAddable
                    }

                    HTTP_CONFLICT -> {
                        // Added elsewhere and not loaded here yet
                        scope.launch { refresh() }
                        AddResult.AlreadyOnShelf
                    }

                    else -> {
                        AddResult.Failed
                    }
                }
            }

            ApiResult.NoConnection -> {
                AddResult.NoConnection
            }

            ApiResult.Failed -> {
                AddResult.Failed
            }
        }
    }

    override suspend fun createPrivateBook(draft: PrivateBookDraft): SaveResult {
        val generation = local.currentGeneration()

        return when (val result = api.createPrivateBook(draft.toDto())) {
            is ApiResult.Success -> {
                val book = result.body.toEntity(position = 0)
                storeAdded(generation, book)
                SaveResult.Saved(book.toBook())
            }

            is ApiResult.HttpError -> {
                val fields = result.fieldErrors.mapNotNull(::bookFieldOf).toSet()
                if (result.status == HTTP_BAD_REQUEST && fields.isNotEmpty()) SaveResult.Invalid(fields) else SaveResult.Failed
            }

            ApiResult.NoConnection -> {
                SaveResult.NoConnection
            }

            ApiResult.Failed -> {
                SaveResult.Failed
            }
        }
    }

    // In the application scope, so a refresh goes on when the screen that asked for it is gone
    private suspend fun startOrJoinRefresh(): Deferred<Boolean> =
        mutex.withLock {
            val generation = local.currentGeneration()

            // A refresh of an earlier session is useless to this one, its answer will be dropped
            inFlight?.takeIf { it.generation == generation && it.result.isActive }?.let { return it.result }

            val result = scope.async { load(generation) }
            inFlight = InFlightRefresh(generation, result)

            result
        }

    /** Under the same lock as the write of a refresh, so the book is either in that write or stored after it. */
    private suspend fun storeAdded(
        generation: Int,
        book: BookEntity,
    ) {
        mutex.withLock {
            if (inFlight?.result?.isActive == true) addedDuringRefresh += AddedBook(generation, book)
            tryToWrite(generation) { addOnTop(book) }
        }
    }

    private suspend fun load(generation: Int): Boolean =
        try {
            local.setRefreshState(generation, RefreshState.RUNNING)

            val books = api.books()
            val saved = books != null && mutex.withLock { tryToWrite(generation) { replaceBooks(withAddedOnTop(generation, books)) } }

            local.setRefreshState(generation, if (saved) RefreshState.IDLE else RefreshState.FAILED)
            saved
        } finally {
            // Books added after the write are stored after it; older sessions' books are of no use any more
            withContext(NonCancellable) { mutex.withLock { addedDuringRefresh.removeAll { it.generation <= generation } } }
        }

    /** The books added during this refresh go first, newest first, unless its answer already has them. */
    private fun withAddedOnTop(
        generation: Int,
        books: List<BookDto>,
    ): List<BookEntity> {
        val added =
            addedDuringRefresh
                .filter { it.generation == generation && books.none { book -> book.id == it.book.id } }
                .map { it.book }
                .asReversed()

        return (added + books.map { it.toEntity(position = 0) }).mapIndexed { index, book -> book.copy(position = index) }
    }

    /** A full disk must not crash the app; the books can be loaded again. */
    private suspend fun tryToWrite(
        generation: Int,
        change: suspend BookDao.() -> Unit,
    ): Boolean =
        try {
            local.write(generation, change)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }

    /** The backend names list items like `authors[0]`. */
    private fun bookFieldOf(name: String): BookField? =
        when (name.substringBefore('[')) {
            "title" -> BookField.TITLE
            "authors" -> BookField.AUTHORS
            "publisher" -> BookField.PUBLISHER
            "isbn" -> BookField.ISBN
            "publicationYear" -> BookField.PUBLICATION_YEAR
            "pageCount" -> BookField.PAGE_COUNT
            "language" -> BookField.LANGUAGE
            else -> null
        }

    private class InFlightRefresh(
        val generation: Int,
        val result: Deferred<Boolean>,
    )

    private class AddedBook(
        val generation: Int,
        val book: BookEntity,
    )
}

private const val HTTP_BAD_REQUEST = 400
private const val HTTP_NOT_FOUND = 404
private const val HTTP_CONFLICT = 409

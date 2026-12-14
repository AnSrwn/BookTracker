package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.RefreshState
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder
import com.sauerwein.booktracker.data.ApplicationScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.Singleton

@Singleton
internal class RoomBookRepository(
    private val local: BookLocalDataSource,
    private val api: BooksApi,
    private val scope: ApplicationScope,
) : BookRepository {
    private val mutex = Mutex()

    private var inFlight: InFlightRefresh? = null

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

    private suspend fun load(generation: Int): Boolean {
        local.setRefreshState(generation, RefreshState.RUNNING)

        val books = api.books()
        val saved =
            books != null &&
                tryToWrite(generation) { replaceBooks(books.mapIndexed { index, book -> book.toEntity(position = index) }) }

        local.setRefreshState(generation, if (saved) RefreshState.IDLE else RefreshState.FAILED)

        return saved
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

    private class InFlightRefresh(
        val generation: Int,
        val result: Deferred<Boolean>,
    )
}

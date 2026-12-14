package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.Book
import com.sauerwein.booktracker.core.book.BookId
import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.RefreshState
import com.sauerwein.booktracker.core.book.Shelf
import com.sauerwein.booktracker.core.book.SortOrder
import com.sauerwein.booktracker.data.ApplicationScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.Singleton
import kotlin.time.Duration.Companion.seconds

@Singleton
internal class RoomBookRepository(
    private val source: BookDaoSource,
    private val store: BookStore,
    private val api: BooksApi,
    private val scope: ApplicationScope,
) : BookRepository {
    private val mutex = Mutex()

    private var inFlight: InFlightRefresh? = null

    override val shelf: Flow<Shelf> =
        readLatest { dao ->
            dao
                .observeShelf()
                .map { it?.toShelf() ?: Shelf() }
                .retryReads {
                    // The screen then offers to try again
                    store.setRefreshState(store.currentGeneration(), RefreshState.FAILED)
                    emit(Shelf())
                }
        }

    override val refreshState: StateFlow<RefreshState> get() = store.refreshState

    override fun book(id: BookId): Flow<Book?> =
        readLatest { dao ->
            dao
                .observeBook(id.value)
                .map { it?.toBook() }
                .retryReads()
        }

    override suspend fun refresh(): Boolean = startOrJoinRefresh().await()

    override suspend fun refreshBook(id: BookId) {
        val generation = store.currentGeneration()
        val book = api.book(id) ?: return

        tryToWrite(generation) { updateBook(book.toEntity(position = 0)) }
    }

    override suspend fun setSortOrder(order: SortOrder) {
        tryToWrite(store.currentGeneration()) { saveSortOrder(order.name) }
    }

    // In the application scope, so a refresh goes on when the screen that asked for it is gone
    private suspend fun startOrJoinRefresh(): Deferred<Boolean> =
        mutex.withLock {
            val generation = store.currentGeneration()

            // A refresh of an earlier session is useless to this one, its answer will be dropped
            inFlight?.takeIf { it.generation == generation && it.result.isActive }?.let { return it.result }

            val result = scope.async { load(generation) }
            inFlight = InFlightRefresh(generation, result)

            result
        }

    private suspend fun load(generation: Int): Boolean {
        store.setRefreshState(generation, RefreshState.RUNNING)

        val books = api.books()
        val saved =
            books != null &&
                tryToWrite(generation) { replaceBooks(books.mapIndexed { index, book -> book.toEntity(position = index) }) }

        store.setRefreshState(generation, if (saved) RefreshState.IDLE else RefreshState.FAILED)

        return saved
    }

    /** A full disk must not crash the app; the books can be loaded again. */
    private suspend fun tryToWrite(
        generation: Int,
        change: suspend BookDao.() -> Unit,
    ): Boolean =
        try {
            store.write(generation, change)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }

    /** Moves on to the new database if the old one is replaced, also while [retryReads] waits. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> readLatest(read: (BookDao) -> Flow<T>): Flow<T> = source.dao.flatMapLatest(read).distinctUntilChanged()

    /** A database that cannot be read must not crash the app either, so this keeps trying. */
    private fun <T> Flow<T>.retryReads(onFailure: suspend FlowCollector<T>.() -> Unit = {}): Flow<T> =
        retryWhen { cause, _ ->
            if (cause !is Exception) return@retryWhen false

            onFailure()
            delay(READ_RETRY_DELAY)

            true
        }

    private class InFlightRefresh(
        val generation: Int,
        val result: Deferred<Boolean>,
    )

    private companion object {
        val READ_RETRY_DELAY = 5.seconds
    }
}

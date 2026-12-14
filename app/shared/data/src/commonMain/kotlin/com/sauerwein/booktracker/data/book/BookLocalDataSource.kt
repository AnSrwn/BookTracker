package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.models.RefreshState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds

/**
 * The only access to the book tables. Each [clear] starts a new generation, and a write for an older
 * one is dropped: an answer that arrives after a sign-out never brings back the last user's books.
 */
@Singleton
internal class BookLocalDataSource(
    private val daos: BookDaoProvider,
) {
    private val mutex = Mutex()

    private var generation = 0

    private val mutableRefreshState = MutableStateFlow(RefreshState.IDLE)

    val refreshState: StateFlow<RefreshState> = mutableRefreshState.asStateFlow()

    /** Null while nothing is stored, and also while the database cannot be read. Then the refresh counts as failed. */
    fun observeShelf(): Flow<ShelfWithBooks?> =
        readLatest { dao ->
            dao.observeShelf().retryReads {
                // The screen then offers to try again
                setRefreshState(currentGeneration(), RefreshState.FAILED)
                emit(null)
            }
        }

    /** Null if the book is not stored. Emits nothing while the database cannot be read. */
    fun observeBook(id: String): Flow<BookEntity?> = readLatest { dao -> dao.observeBook(id).retryReads() }

    /** Take it before the request whose answer you want to write. */
    suspend fun currentGeneration(): Int = mutex.withLock { generation }

    /** Returns false if the data was cleared since [generation]. */
    suspend fun write(
        generation: Int,
        change: suspend BookDao.() -> Unit,
    ): Boolean =
        mutex.withLock {
            if (generation != this.generation) return false
            daos.dao.value.change()
            true
        }

    suspend fun setRefreshState(
        generation: Int,
        state: RefreshState,
    ) {
        mutex.withLock { if (generation == this.generation) mutableRefreshState.value = state }
    }

    suspend fun clear() {
        mutex.withLock {
            generation++
            mutableRefreshState.value = RefreshState.IDLE

            try {
                daos.dao.value.deleteAll()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // A damaged database would fail each time, and then nobody could sign in again
                daos.recreate()
                daos.dao.value.deleteAll()
            }
        }
    }

    /** Moves on to the new database if the old one is replaced, also while [retryReads] waits. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> readLatest(read: (BookDao) -> Flow<T>): Flow<T> = daos.dao.flatMapLatest(read)

    /** A database that cannot be read must not crash the app, so this keeps trying. */
    private fun <T> Flow<T>.retryReads(onFailure: suspend FlowCollector<T>.() -> Unit = {}): Flow<T> =
        retryWhen { cause, _ ->
            if (cause !is Exception) return@retryWhen false

            onFailure()
            delay(READ_RETRY_DELAY)

            true
        }

    private companion object {
        val READ_RETRY_DELAY = 5.seconds
    }
}

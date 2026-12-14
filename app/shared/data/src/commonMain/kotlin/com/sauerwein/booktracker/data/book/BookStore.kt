package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.RefreshState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.Singleton
import kotlin.coroutines.cancellation.CancellationException

/**
 * The only writer of the book tables. Each [clear] starts a new generation, and a write for an older
 * one is dropped: an answer that arrives after a sign-out never brings back the last user's books.
 */
@Singleton
internal class BookStore(
    private val source: BookDaoSource,
) {
    private val mutex = Mutex()

    private var generation = 0

    private val mutableRefreshState = MutableStateFlow(RefreshState.IDLE)

    val refreshState: StateFlow<RefreshState> = mutableRefreshState.asStateFlow()

    /** Take it before the request whose answer you want to write. */
    suspend fun currentGeneration(): Int = mutex.withLock { generation }

    /** Returns false if the data was cleared since [generation]. */
    suspend fun write(
        generation: Int,
        change: suspend BookDao.() -> Unit,
    ): Boolean =
        mutex.withLock {
            if (generation != this.generation) return false
            source.dao.value.change()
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
                source.dao.value.deleteAll()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // A damaged database would fail each time, and then nobody could sign in again
                source.recreate()
                source.dao.value.deleteAll()
            }
        }
    }
}

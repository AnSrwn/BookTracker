package com.sauerwein.booktracker.data.local

import com.sauerwein.booktracker.data.book.BookLocalDataSource
import com.sauerwein.booktracker.data.cover.CoverCache
import org.koin.core.annotation.Singleton

/** Everything on the device that belongs to the signed-in user, except the session itself. */
internal interface LocalUserData {
    suspend fun clear()
}

@Singleton
internal class StoredUserData(
    private val books: BookLocalDataSource,
    private val covers: CoverCache,
) : LocalUserData {
    override suspend fun clear() = clearAll(books::clear, covers::clear)
}

/** Clears every store, also when one fails, and then throws the first failure. */
internal suspend fun clearAll(vararg stores: suspend () -> Unit) {
    var failure: Throwable? = null

    for (clear in stores) {
        try {
            clear()
        } catch (e: Throwable) {
            if (failure == null) failure = e
        }
    }

    failure?.let { throw it }
}

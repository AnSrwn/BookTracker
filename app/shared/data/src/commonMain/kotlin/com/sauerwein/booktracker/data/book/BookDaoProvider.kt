package com.sauerwein.booktracker.data.book

import kotlinx.coroutines.flow.StateFlow

/** Gives access to the book tables. The [dao] changes when the database is replaced, so do not keep it. */
internal interface BookDaoProvider {
    val dao: StateFlow<BookDao>

    /** Deletes the database, also a damaged one, and starts with an empty one. */
    suspend fun recreate()
}

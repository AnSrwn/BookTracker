package com.sauerwein.booktracker.core.book

import com.sauerwein.booktracker.core.book.models.AddResult
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.PrivateBookDraft
import com.sauerwein.booktracker.core.book.models.RefreshState
import com.sauerwein.booktracker.core.book.models.SaveResult
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** The user's books. Reads come from the device; the refresh functions update it from the backend. */
interface BookRepository {
    val shelf: Flow<Shelf>

    val refreshState: StateFlow<RefreshState>

    /** Null when the book is not on the shelf. */
    fun book(id: BookId): Flow<Book?>

    /** Returns false if the books could not be loaded. Callers at the same time share one request. */
    suspend fun refresh(): Boolean

    /** Updates one book on the shelf. Never adds one; a failure changes nothing. */
    suspend fun refreshBook(id: BookId)

    suspend fun setSortOrder(order: SortOrder)

    /** Adds the catalog book with this hit id and puts it on top of the shelf. */
    suspend fun addCatalogBook(hitId: String): AddResult

    /** Creates a private book and puts it on top of the shelf. */
    suspend fun createPrivateBook(draft: PrivateBookDraft): SaveResult
}

package com.sauerwein.booktracker.ui.feature.bookshelf

import com.sauerwein.booktracker.core.book.Book
import com.sauerwein.booktracker.core.book.BookId
import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.RefreshState
import com.sauerwein.booktracker.core.book.Shelf
import com.sauerwein.booktracker.core.book.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class FakeBookRepository : BookRepository {
    override val shelf = MutableStateFlow(Shelf())

    override val refreshState = MutableStateFlow(RefreshState.IDLE)

    var refreshes = 0

    val refreshedBooks = mutableListOf<BookId>()

    var onRefresh: suspend () -> Boolean = { true }

    override fun book(id: BookId): Flow<Book?> = shelf.map { shelf -> shelf.books.firstOrNull { it.id == id } }

    override suspend fun refresh(): Boolean {
        refreshes++
        return onRefresh()
    }

    override suspend fun refreshBook(id: BookId) {
        refreshedBooks += id
    }

    override suspend fun setSortOrder(order: SortOrder) {
        shelf.update { it.copy(sortOrder = order) }
    }
}

package com.sauerwein.booktracker.ui.feature.addbook

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.AddResult
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.PrivateBookDraft
import com.sauerwein.booktracker.core.book.models.RefreshState
import com.sauerwein.booktracker.core.book.models.SaveResult
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder
import com.sauerwein.booktracker.core.catalog.CatalogRepository
import com.sauerwein.booktracker.core.catalog.models.SearchResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeBookRepository : BookRepository {
    override val shelf = MutableStateFlow(Shelf())

    override val refreshState = MutableStateFlow(RefreshState.IDLE)

    val addedIds = mutableListOf<String>()
    val drafts = mutableListOf<PrivateBookDraft>()

    var onAdd: suspend (String) -> AddResult = { AddResult.Failed }
    var onSave: suspend (PrivateBookDraft) -> SaveResult = { SaveResult.Failed }

    override fun book(id: BookId): Flow<Book?> = shelf.map { shelf -> shelf.books.firstOrNull { it.id == id } }

    override suspend fun refresh(): Boolean = true

    override suspend fun refreshBook(id: BookId) {}

    override suspend fun setSortOrder(order: SortOrder) {}

    override suspend fun addCatalogBook(hitId: String): AddResult {
        addedIds += hitId
        return onAdd(hitId)
    }

    override suspend fun createPrivateBook(draft: PrivateBookDraft): SaveResult {
        drafts += draft
        return onSave(draft)
    }
}

internal class FakeCatalogRepository : CatalogRepository {
    val queries = mutableListOf<String>()

    var onSearch: suspend (String) -> SearchResult = { SearchResult.Found(emptyList()) }

    override suspend fun search(query: String): SearchResult {
        queries += query
        return onSearch(query)
    }
}

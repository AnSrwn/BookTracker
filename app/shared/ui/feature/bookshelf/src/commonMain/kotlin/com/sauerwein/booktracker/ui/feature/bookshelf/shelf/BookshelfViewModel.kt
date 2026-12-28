package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import androidx.lifecycle.viewModelScope
import com.sauerwein.booktracker.core.book.models.RefreshState
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.usecases.ArrangeBooksUseCase
import com.sauerwein.booktracker.core.book.usecases.ObserveRefreshStateUseCase
import com.sauerwein.booktracker.core.book.usecases.ObserveShelfUseCase
import com.sauerwein.booktracker.core.book.usecases.RefreshBooksUseCase
import com.sauerwein.booktracker.core.book.usecases.SetSortOrderUseCase
import com.sauerwein.booktracker.ui.common.ScreenViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class BookshelfViewModel(
    observeShelf: ObserveShelfUseCase,
    observeRefreshState: ObserveRefreshStateUseCase,
    private val arrangeBooks: ArrangeBooksUseCase,
    private val refreshBooks: RefreshBooksUseCase,
    private val setSortOrder: SetSortOrderUseCase,
) : ScreenViewModel<BookshelfState, BookshelfEvent, BookshelfEffect>(BookshelfState()) {
    private val query = MutableStateFlow("")

    init {
        // Two steps, so a change of the refresh state does not search and sort again
        val loaded = combine(observeShelf(), query, ::loadedContent)
        combine(loaded, observeRefreshState(), ::contentFor).collectIntoState { copy(content = it) }
    }

    override fun onEvent(event: BookshelfEvent) {
        when (event) {
            is BookshelfEvent.BookClicked -> {
                sendEffect(BookshelfEffect.OpenBook(event.id))
            }

            is BookshelfEvent.QueryChanged -> {
                updateState { copy(query = event.query) }
                query.value = event.query
            }

            is BookshelfEvent.SortOrderSelected -> {
                viewModelScope.launch { setSortOrder(event.order) }
            }

            BookshelfEvent.Pulled -> {
                refreshAfterPull()
            }

            // Success and failure show up in the content
            BookshelfEvent.TryAgainClicked -> {
                viewModelScope.launch { refreshBooks() }
            }

            BookshelfEvent.AddBookClicked -> {
                sendEffect(BookshelfEffect.OpenAddBook)
            }

            BookshelfEvent.SearchAllBooksClicked -> {
                sendEffect(BookshelfEffect.SearchCatalog(state.value.query.trim()))
            }
        }
    }

    private fun contentFor(
        loaded: BookshelfContentState?,
        refresh: RefreshState,
    ): BookshelfContentState = loaded ?: if (refresh == RefreshState.FAILED) BookshelfContentState.Failed else BookshelfContentState.Loading

    /** Null if the books were never loaded on this device. */
    private fun loadedContent(
        shelf: Shelf,
        query: String,
    ): BookshelfContentState? =
        when {
            !shelf.isLoaded -> {
                null
            }

            shelf.books.isEmpty() -> {
                BookshelfContentState.Empty
            }

            else -> {
                BookshelfContentState.Books(
                    total = shelf.books.size,
                    sortOrder = shelf.sortOrder,
                    query = query.trim(),
                    matches = arrangeBooks(shelf, query),
                )
            }
        }

    private fun refreshAfterPull() {
        if (state.value.isPulling) return
        updateState { copy(isPulling = true) }

        viewModelScope.launch {
            val refreshed = refreshBooks()
            updateState { copy(isPulling = false) }

            if (!refreshed) sendEffect(BookshelfEffect.ShowRefreshFailed)
        }
    }
}

package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.SortOrder

data class BookshelfState(
    val content: BookshelfContentState = BookshelfContentState.Starting,
    val query: String = "",
    /** Only while the user waits for their own pull, not during automatic refreshes. */
    val isPulling: Boolean = false,
)

sealed interface BookshelfContentState {
    /** The device has not read its stored books yet, which takes a moment. */
    data object Starting : BookshelfContentState

    /** The books were never loaded on this device. */
    data object Loading : BookshelfContentState

    /** Like [Loading], but the last attempt failed. */
    data object Failed : BookshelfContentState

    data object Empty : BookshelfContentState

    data class Books(
        val total: Int,
        val sortOrder: SortOrder,
        /** The search that led to [matches]. */
        val query: String,
        /** Empty if nothing matches [query]. */
        val matches: List<Book>,
    ) : BookshelfContentState
}

sealed interface BookshelfEvent {
    data class BookClicked(
        val id: BookId,
    ) : BookshelfEvent

    data class QueryChanged(
        val query: String,
    ) : BookshelfEvent

    data class SortOrderSelected(
        val order: SortOrder,
    ) : BookshelfEvent

    data object Pulled : BookshelfEvent

    data object TryAgainClicked : BookshelfEvent

    data object AddBookClicked : BookshelfEvent

    data object SearchAllBooksClicked : BookshelfEvent
}

sealed interface BookshelfEffect {
    data class OpenBook(
        val id: BookId,
    ) : BookshelfEffect

    data object OpenAddBook : BookshelfEffect

    /** Searches the whole catalog for what the user typed on the shelf. */
    data class SearchCatalog(
        val query: String,
    ) : BookshelfEffect

    data object ShowRefreshFailed : BookshelfEffect
}

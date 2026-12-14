package com.sauerwein.booktracker.ui.feature.bookshelf.detail

import com.sauerwein.booktracker.core.book.models.Book

data class BookDetailState(
    /** Null for the moment it takes to read the book from the device. */
    val book: Book? = null,
)

sealed interface BookDetailEvent {
    data object BackClicked : BookDetailEvent
}

sealed interface BookDetailEffect {
    data object NavigateBack : BookDetailEffect
}

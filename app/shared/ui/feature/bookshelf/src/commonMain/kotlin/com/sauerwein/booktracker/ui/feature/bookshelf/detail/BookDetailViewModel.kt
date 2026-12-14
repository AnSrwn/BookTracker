package com.sauerwein.booktracker.ui.feature.bookshelf.detail

import androidx.lifecycle.viewModelScope
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.usecases.ObserveBookUseCase
import com.sauerwein.booktracker.core.book.usecases.RefreshBookUseCase
import com.sauerwein.booktracker.ui.common.ScreenViewModel
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class BookDetailViewModel(
    @InjectedParam bookId: String,
    observeBook: ObserveBookUseCase,
    private val refreshBook: RefreshBookUseCase,
) : ScreenViewModel<BookDetailState, BookDetailEvent, BookDetailEffect>(BookDetailState()) {
    init {
        val id = BookId(bookId)

        viewModelScope.launch {
            observeBook(id).collect { book ->
                // Null once the book is no longer on the shelf, e.g. after it was removed on another device.
                // The last content stays while the screen closes.
                if (book == null) sendEffect(BookDetailEffect.NavigateBack) else updateState { copy(book = book) }
            }
        }

        viewModelScope.launch { refreshBook(id) }
    }

    override fun onEvent(event: BookDetailEvent) {
        when (event) {
            BookDetailEvent.BackClicked -> sendEffect(BookDetailEffect.NavigateBack)
        }
    }
}

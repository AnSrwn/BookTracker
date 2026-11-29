package com.sauerwein.booktracker.ui.feature.bookshelf.detail

import com.sauerwein.booktracker.ui.common.ScreenViewModel
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class BookDetailViewModel : ScreenViewModel<Unit, BookDetailEvent, BookDetailEffect>(Unit) {
    override fun onEvent(event: BookDetailEvent) {
        when (event) {
            BookDetailEvent.BackClicked -> sendEffect(BookDetailEffect.NavigateBack)
        }
    }
}

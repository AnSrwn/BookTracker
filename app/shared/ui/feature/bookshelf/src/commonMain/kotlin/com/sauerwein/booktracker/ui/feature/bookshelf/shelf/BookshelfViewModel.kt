package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import com.sauerwein.booktracker.ui.common.ScreenViewModel
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class BookshelfViewModel : ScreenViewModel<Unit, BookshelfEvent, BookshelfEffect>(Unit) {
    override fun onEvent(event: BookshelfEvent) {
        when (event) {
            BookshelfEvent.OpenSampleBookClicked -> sendEffect(BookshelfEffect.OpenBook(bookId = "sample"))
        }
    }
}

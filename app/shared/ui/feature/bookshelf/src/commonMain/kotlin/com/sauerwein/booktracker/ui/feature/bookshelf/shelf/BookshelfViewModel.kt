package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import com.sauerwein.booktracker.ui.common.ScreenViewModel
import org.koin.core.annotation.KoinViewModel

/** Receives every event of [BookshelfScreen] and turns it into navigation effects (D53, D54). Placeholder: no state yet. */
@KoinViewModel
class BookshelfViewModel : ScreenViewModel<Unit, BookshelfEvent, BookshelfEffect>(Unit) {
    override fun onEvent(event: BookshelfEvent) {
        when (event) {
            BookshelfEvent.OpenSampleBookClicked -> sendEffect(BookshelfEffect.OpenBook(bookId = "sample"))
        }
    }
}

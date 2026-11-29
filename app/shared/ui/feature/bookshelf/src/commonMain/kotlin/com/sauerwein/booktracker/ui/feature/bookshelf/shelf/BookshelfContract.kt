package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

sealed interface BookshelfEvent {
    data object OpenSampleBookClicked : BookshelfEvent
}

sealed interface BookshelfEffect {
    data class OpenBook(
        val bookId: String,
    ) : BookshelfEffect
}

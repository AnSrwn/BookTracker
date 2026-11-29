package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

// The contract of a placeholder screen (D52): no state (the ViewModel uses Unit), one event,
// and the navigation effect the ViewModel sends for it (D53).

/** What the user does on [BookshelfScreen]. */
sealed interface BookshelfEvent {
    data object OpenSampleBookClicked : BookshelfEvent
}

/** One-off reactions of [BookshelfViewModel] that [BookshelfDestination] handles. */
sealed interface BookshelfEffect {
    data class OpenBook(
        val bookId: String,
    ) : BookshelfEffect
}

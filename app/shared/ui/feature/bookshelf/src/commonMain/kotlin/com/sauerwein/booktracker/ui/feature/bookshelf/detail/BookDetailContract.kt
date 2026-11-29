package com.sauerwein.booktracker.ui.feature.bookshelf.detail

// The contract of a placeholder screen (D52): no state (the ViewModel uses Unit), one event,
// and the navigation effect the ViewModel sends for it (D53).

/** What the user does on [BookDetailScreen]. */
sealed interface BookDetailEvent {
    data object BackClicked : BookDetailEvent
}

/** One-off reactions of [BookDetailViewModel] that [BookDetailDestination] handles. */
sealed interface BookDetailEffect {
    data object NavigateBack : BookDetailEffect
}

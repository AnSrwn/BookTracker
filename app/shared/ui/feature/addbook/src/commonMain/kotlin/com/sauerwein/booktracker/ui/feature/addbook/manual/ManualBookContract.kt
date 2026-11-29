package com.sauerwein.booktracker.ui.feature.addbook.manual

// The contract of a placeholder screen (D52): no state (the ViewModel uses Unit), one event,
// and the navigation effect the ViewModel sends for it (D53).

/** What the user does on [ManualBookScreen]. */
sealed interface ManualBookEvent {
    data object BackClicked : ManualBookEvent
}

/** One-off reactions of [ManualBookViewModel] that [ManualBookDestination] handles. */
sealed interface ManualBookEffect {
    data object NavigateBack : ManualBookEffect
}

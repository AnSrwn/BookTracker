package com.sauerwein.booktracker.ui.feature.account.about

// The contract of a placeholder screen (D52): no state (the ViewModel uses Unit), one event,
// and the navigation effect the ViewModel sends for it (D53).

/** What the user does on [AboutScreen]. */
sealed interface AboutEvent {
    data object BackClicked : AboutEvent
}

/** One-off reactions of [AboutViewModel] that [AboutDestination] handles. */
sealed interface AboutEffect {
    data object NavigateBack : AboutEffect
}

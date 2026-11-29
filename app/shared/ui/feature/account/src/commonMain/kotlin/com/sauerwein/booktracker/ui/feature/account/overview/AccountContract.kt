package com.sauerwein.booktracker.ui.feature.account.overview

// The contract of a placeholder screen (D52): no state (the ViewModel uses Unit), one event,
// and the navigation effect the ViewModel sends for it (D53).

/** What the user does on [AccountScreen]. */
sealed interface AccountEvent {
    data object AboutClicked : AccountEvent
}

/** One-off reactions of [AccountViewModel] that [AccountDestination] handles. */
sealed interface AccountEffect {
    data object OpenAbout : AccountEffect
}

package com.sauerwein.booktracker.ui.feature.account.overview

sealed interface AccountEvent {
    data object AboutClicked : AccountEvent
}

sealed interface AccountEffect {
    data object OpenAbout : AccountEffect
}

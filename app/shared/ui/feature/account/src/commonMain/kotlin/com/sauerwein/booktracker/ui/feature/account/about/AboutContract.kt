package com.sauerwein.booktracker.ui.feature.account.about

sealed interface AboutEvent {
    data object BackClicked : AboutEvent
}

sealed interface AboutEffect {
    data object NavigateBack : AboutEffect
}

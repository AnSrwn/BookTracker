package com.sauerwein.booktracker.ui.feature.addbook.manual

sealed interface ManualBookEvent {
    data object BackClicked : ManualBookEvent
}

sealed interface ManualBookEffect {
    data object NavigateBack : ManualBookEffect
}

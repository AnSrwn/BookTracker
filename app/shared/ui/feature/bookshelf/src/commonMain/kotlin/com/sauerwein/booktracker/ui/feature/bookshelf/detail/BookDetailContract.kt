package com.sauerwein.booktracker.ui.feature.bookshelf.detail

sealed interface BookDetailEvent {
    data object BackClicked : BookDetailEvent
}

sealed interface BookDetailEffect {
    data object NavigateBack : BookDetailEffect
}

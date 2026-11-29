package com.sauerwein.booktracker.ui.feature.addbook.search

data class AddBookState(
    val query: String = "",
) {
    val canSearch: Boolean get() = query.isNotBlank()
}

sealed interface AddBookEvent {
    data class QueryChanged(
        val query: String,
    ) : AddBookEvent

    data object SearchSubmitted : AddBookEvent

    data object AddManuallyClicked : AddBookEvent
}

sealed interface AddBookEffect {
    // Placeholder until the catalog search exists
    data class ShowSearchNotAvailable(
        val query: String,
    ) : AddBookEffect

    data object OpenManualBook : AddBookEffect
}

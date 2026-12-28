package com.sauerwein.booktracker.ui.feature.addbook.search

import com.sauerwein.booktracker.core.catalog.models.CatalogHit

data class AddBookState(
    val query: String = "",
    val content: AddBookContentState = AddBookContentState.Start,
) {
    /** Scanning needs a connection too. */
    val canScan: Boolean get() = content != AddBookContentState.Offline
}

sealed interface AddBookContentState {
    /** Nothing searched yet. */
    data object Start : AddBookContentState

    data object Searching : AddBookContentState

    data class Results(
        val rows: List<HitRowState>,
    ) : AddBookContentState

    data object NoResults : AddBookContentState

    data object Offline : AddBookContentState

    data object Failed : AddBookContentState
}

data class HitRowState(
    val hit: CatalogHit,
    val action: Action,
) {
    enum class Action {
        ADD,
        ADDING,

        /** Added on this screen. */
        ADDED,
        IN_YOUR_BOOKS,

        /** The catalog can't add this hit. */
        NONE,
    }
}

sealed interface AddBookEvent {
    data class QueryChanged(
        val query: String,
    ) : AddBookEvent

    data object SearchSubmitted : AddBookEvent

    data object TryAgainClicked : AddBookEvent

    data class AddClicked(
        val hit: CatalogHit,
    ) : AddBookEvent

    data object AddByHandClicked : AddBookEvent

    data object ScanClicked : AddBookEvent
}

sealed interface AddBookEffect {
    data class ShowAdded(
        val title: String,
    ) : AddBookEffect

    /** [retry] adds the book again. */
    data class ShowAddFailed(
        val title: String,
        val retry: () -> Unit,
    ) : AddBookEffect

    /** The catalog can't add this book; the user may enter it in an empty form. */
    data object ShowNotAddable : AddBookEffect

    data class OpenManualBook(
        val title: String,
        val isbn: String,
    ) : AddBookEffect

    data object ShowScanComingSoon : AddBookEffect
}

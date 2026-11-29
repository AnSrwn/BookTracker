package com.sauerwein.booktracker.ui.feature.addbook.search

import com.sauerwein.booktracker.ui.common.ScreenViewModel
import org.koin.core.annotation.KoinViewModel

/** Receives every event of [AddBookScreen] (D53): holds the query, checks a search, and sends messages and navigation as effects. */
@KoinViewModel
class AddBookViewModel : ScreenViewModel<AddBookState, AddBookEvent, AddBookEffect>(AddBookState()) {
    override fun onEvent(event: AddBookEvent) {
        when (event) {
            is AddBookEvent.QueryChanged -> {
                updateState { copy(query = event.query) }
            }

            AddBookEvent.SearchSubmitted -> {
                val state = state.value
                if (state.canSearch) sendEffect(AddBookEffect.ShowSearchNotAvailable(state.query.trim()))
            }

            AddBookEvent.AddManuallyClicked -> {
                sendEffect(AddBookEffect.OpenManualBook)
            }
        }
    }
}

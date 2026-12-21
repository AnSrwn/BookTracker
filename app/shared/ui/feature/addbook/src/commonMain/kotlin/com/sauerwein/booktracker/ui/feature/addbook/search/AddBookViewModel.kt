package com.sauerwein.booktracker.ui.feature.addbook.search

import androidx.lifecycle.viewModelScope
import com.sauerwein.booktracker.core.book.isValidIsbn
import com.sauerwein.booktracker.core.book.models.AddResult
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.usecases.AddCatalogBookUseCase
import com.sauerwein.booktracker.core.book.usecases.ObserveShelfUseCase
import com.sauerwein.booktracker.core.catalog.models.CatalogHit
import com.sauerwein.booktracker.core.catalog.models.SearchResult
import com.sauerwein.booktracker.core.catalog.usecases.SearchCatalogUseCase
import com.sauerwein.booktracker.ui.common.ScreenViewModel
import com.sauerwein.booktracker.ui.navigation.AddBookKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class AddBookViewModel(
    @InjectedParam key: AddBookKey,
    observeShelf: ObserveShelfUseCase,
    private val searchCatalog: SearchCatalogUseCase,
    private val addCatalogBook: AddCatalogBookUseCase,
) : ScreenViewModel<AddBookState, AddBookEvent, AddBookEffect>(AddBookState(query = key.query)) {
    private val search = MutableStateFlow<SearchState>(SearchState.Start)

    /** Hit ids, because a hit not stored yet gets another id once it is on the shelf. */
    private val rowStates = MutableStateFlow(RowStates())

    private var searchJob: Job? = null

    init {
        combine(search, observeShelf(), rowStates, ::contentFor).collectIntoState { copy(content = it) }

        if (key.query.isNotBlank()) startSearch()
    }

    override fun onEvent(event: AddBookEvent) {
        when (event) {
            is AddBookEvent.QueryChanged -> {
                updateState { copy(query = event.query) }
            }

            AddBookEvent.SearchSubmitted, AddBookEvent.TryAgainClicked -> {
                startSearch()
            }

            is AddBookEvent.AddClicked -> {
                add(event.hit)
            }

            AddBookEvent.AddByHandClicked -> {
                openManualBook()
            }

            AddBookEvent.ScanClicked -> {
                sendEffect(AddBookEffect.ShowScanComingSoon)
            }
        }
    }

    private fun startSearch() {
        val query = state.value.query.trim()
        if (query.isEmpty()) return

        // The latest search wins; an older answer must not replace its results
        searchJob?.cancel()
        search.value = SearchState.Searching
        searchJob = viewModelScope.launch { search.value = SearchState.Done(query, searchCatalog(query)) }
    }

    private fun add(hit: CatalogHit) {
        val id = hit.id ?: return
        if (id in rowStates.value.adding) return
        rowStates.update { it.copy(adding = it.adding + id) }

        viewModelScope.launch {
            val result = addCatalogBook(id)
            rowStates.update { it.copy(adding = it.adding - id) }

            when (result) {
                is AddResult.Added -> {
                    rowStates.update { it.copy(added = it.added + id) }
                    sendEffect(AddBookEffect.ShowAdded(hit.title))
                }

                AddResult.AlreadyOnShelf -> {
                    rowStates.update { it.copy(owned = it.owned + id) }
                }

                AddResult.NotAddable -> {
                    sendEffect(AddBookEffect.ShowNotAddable)
                }

                AddResult.NoConnection, AddResult.Failed -> {
                    sendEffect(AddBookEffect.ShowAddFailed(hit.title, retry = { add(hit) }))
                }
            }
        }
    }

    /** The search text goes where it belongs: an ISBN into the ISBN field, anything else into the title. */
    private fun openManualBook() {
        val done = search.value as? SearchState.Done
        val text = done?.query.orEmpty()

        val effect =
            if (isValidIsbn(
                    text,
                )
            ) {
                AddBookEffect.OpenManualBook(title = "", isbn = text)
            } else {
                AddBookEffect.OpenManualBook(title = text, isbn = "")
            }
        sendEffect(effect)
    }

    private fun contentFor(
        search: SearchState,
        shelf: Shelf,
        rowStates: RowStates,
    ): AddBookContentState =
        when (search) {
            SearchState.Start -> {
                AddBookContentState.Start
            }

            SearchState.Searching -> {
                AddBookContentState.Searching
            }

            is SearchState.Done -> {
                when (val result = search.result) {
                    is SearchResult.Found -> {
                        if (result.hits.isEmpty()) {
                            AddBookContentState.NoResults
                        } else {
                            val shelfIds = shelf.books.map { it.id.value }.toSet()
                            AddBookContentState.Results(result.hits.map { HitRowState(it, rowAction(it, shelfIds, rowStates)) })
                        }
                    }

                    SearchResult.NoConnection -> {
                        AddBookContentState.Offline
                    }

                    SearchResult.Failed -> {
                        AddBookContentState.Failed
                    }
                }
            }
        }

    private fun rowAction(
        hit: CatalogHit,
        shelfIds: Set<String>,
        rowStates: RowStates,
    ): HitRowState.Action {
        val id = hit.id

        return when {
            hit.kind == BookKind.PRIVATE -> HitRowState.Action.IN_YOUR_BOOKS
            id == null -> HitRowState.Action.NONE
            id in rowStates.adding -> HitRowState.Action.ADDING
            id in rowStates.added -> HitRowState.Action.ADDED
            id in rowStates.owned || id in shelfIds -> HitRowState.Action.IN_YOUR_BOOKS
            else -> HitRowState.Action.ADD
        }
    }

    private sealed interface SearchState {
        data object Start : SearchState

        data object Searching : SearchState

        /** [query] is the text that was searched, which the field may no longer show. */
        data class Done(
            val query: String,
            val result: SearchResult,
        ) : SearchState
    }

    private data class RowStates(
        val adding: Set<String> = emptySet(),
        val added: Set<String> = emptySet(),
        /** The backend said they were on the shelf already. */
        val owned: Set<String> = emptySet(),
    )
}

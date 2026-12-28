package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.book.models.RefreshState
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder
import com.sauerwein.booktracker.core.book.usecases.ArrangeBooksUseCase
import com.sauerwein.booktracker.core.book.usecases.ObserveRefreshStateUseCase
import com.sauerwein.booktracker.core.book.usecases.ObserveShelfUseCase
import com.sauerwein.booktracker.core.book.usecases.RefreshBooksUseCase
import com.sauerwein.booktracker.core.book.usecases.SetSortOrderUseCase
import com.sauerwein.booktracker.ui.feature.bookshelf.FakeBookRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookshelfViewModelTest {
    private val repository = FakeBookRepository()

    private val momo = Book(BookId("1"), BookKind.CATALOG, "Momo", authors = listOf("Michael Ende"))
    private val steppenwolf = Book(BookId("2"), BookKind.CATALOG, "Der Steppenwolf", authors = listOf("Hermann Hesse"))

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(repository: BookRepository = this.repository) =
        BookshelfViewModel(
            observeShelf = ObserveShelfUseCase(repository),
            observeRefreshState = ObserveRefreshStateUseCase(repository),
            arrangeBooks = ArrangeBooksUseCase(),
            refreshBooks = RefreshBooksUseCase(repository),
            setSortOrder = SetSortOrderUseCase(repository),
        )

    private fun loaded(vararg books: Book) = Shelf(books.toList(), isLoaded = true)

    private val BookshelfViewModel.books get() = assertIs<BookshelfContentState.Books>(state.value.content)

    private fun TestScope.collectEffects(viewModel: BookshelfViewModel): List<BookshelfEffect> {
        val effects = mutableListOf<BookshelfEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
        return effects
    }

    @Test
    fun untilTheStoredBooksAreReadItShowsNeitherLoadingNorTheFailure() {
        val silent = MutableSharedFlow<Shelf>()
        val viewModel =
            viewModel(
                object : BookRepository by repository {
                    override val shelf: Flow<Shelf> = silent
                },
            )

        RefreshState.entries.forEach {
            repository.refreshState.value = it
            assertEquals(BookshelfContentState.Starting, viewModel.state.value.content)
        }
    }

    @Test
    fun beforeTheFirstLoadItShowsLoadingOrTheFailure() {
        val viewModel = viewModel()
        assertEquals(BookshelfContentState.Loading, viewModel.state.value.content)

        repository.refreshState.value = RefreshState.FAILED
        assertEquals(BookshelfContentState.Failed, viewModel.state.value.content)

        repository.refreshState.value = RefreshState.RUNNING
        assertEquals(BookshelfContentState.Loading, viewModel.state.value.content)
    }

    @Test
    fun aLoadedShelfWithoutBooksIsEmptyWhateverTheRefreshDoes() {
        val viewModel = viewModel()
        repository.shelf.value = loaded()

        RefreshState.entries.forEach {
            repository.refreshState.value = it
            assertEquals(BookshelfContentState.Empty, viewModel.state.value.content)
        }
    }

    @Test
    fun theBooksStayWhenARefreshFails() {
        val viewModel = viewModel()
        repository.shelf.value = loaded(momo, steppenwolf)

        repository.refreshState.value = RefreshState.FAILED

        assertEquals(listOf(momo, steppenwolf), viewModel.books.matches)
        assertEquals(2, viewModel.books.total)
    }

    @Test
    fun typingFiltersTheBooksAndKeepsTheTotal() {
        val viewModel = viewModel()
        repository.shelf.value = loaded(momo, steppenwolf)

        viewModel.onEvent(BookshelfEvent.QueryChanged("hesse "))

        assertEquals("hesse ", viewModel.state.value.query)
        assertEquals(BookshelfContentState.Books(2, SortOrder.RECENTLY_ADDED, "hesse", listOf(steppenwolf)), viewModel.books)
    }

    @Test
    fun theSearchStaysWhenTheBooksRefresh() {
        val viewModel = viewModel()
        repository.shelf.value = loaded(steppenwolf)
        viewModel.onEvent(BookshelfEvent.QueryChanged("momo"))
        assertEquals(emptyList(), viewModel.books.matches)

        repository.shelf.value = loaded(momo, steppenwolf)

        assertEquals(listOf(momo), viewModel.books.matches)
    }

    @Test
    fun theChosenSortOrderIsApplied() {
        val viewModel = viewModel()
        repository.shelf.value = loaded(momo, steppenwolf)

        viewModel.onEvent(BookshelfEvent.SortOrderSelected(SortOrder.TITLE))

        assertEquals(SortOrder.TITLE, viewModel.books.sortOrder)
        assertEquals(listOf(steppenwolf, momo), viewModel.books.matches)
    }

    @Test
    fun onlyAFailedPullShowsAMessage() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)
            repository.shelf.value = loaded(momo)

            repository.refreshState.value = RefreshState.FAILED
            viewModel.onEvent(BookshelfEvent.Pulled)
            assertEquals(emptyList(), effects)

            repository.onRefresh = { false }
            viewModel.onEvent(BookshelfEvent.Pulled)
            assertEquals(listOf<BookshelfEffect>(BookshelfEffect.ShowRefreshFailed), effects)
        }

    @Test
    fun aPullShowsItsProgressAndRunsOnce() {
        val viewModel = viewModel()
        val answer = CompletableDeferred<Boolean>()
        repository.onRefresh = { answer.await() }

        viewModel.onEvent(BookshelfEvent.Pulled)
        viewModel.onEvent(BookshelfEvent.Pulled)
        assertTrue(viewModel.state.value.isPulling)
        assertEquals(1, repository.refreshes)

        answer.complete(true)
        assertFalse(viewModel.state.value.isPulling)
    }

    @Test
    fun tryAgainRefreshesWithoutAMessage() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)
            repository.onRefresh = { false }

            viewModel.onEvent(BookshelfEvent.TryAgainClicked)

            assertEquals(1, repository.refreshes)
            assertEquals(emptyList(), effects)
        }

    @Test
    fun clicksBecomeNavigationEffects() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(BookshelfEvent.BookClicked(momo.id))
            viewModel.onEvent(BookshelfEvent.AddBookClicked)

            assertEquals(listOf(BookshelfEffect.OpenBook(momo.id), BookshelfEffect.OpenAddBook), effects)
        }

    @Test
    fun searchAllBooksCarriesTheTypedText() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(BookshelfEvent.QueryChanged("  dune "))
            viewModel.onEvent(BookshelfEvent.SearchAllBooksClicked)

            assertEquals(listOf<BookshelfEffect>(BookshelfEffect.SearchCatalog("dune")), effects)
        }
}

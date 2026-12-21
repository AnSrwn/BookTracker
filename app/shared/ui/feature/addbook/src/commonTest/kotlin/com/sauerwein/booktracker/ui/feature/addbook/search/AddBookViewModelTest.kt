package com.sauerwein.booktracker.ui.feature.addbook.search

import com.sauerwein.booktracker.core.book.models.AddResult
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.usecases.AddCatalogBookUseCase
import com.sauerwein.booktracker.core.book.usecases.ObserveShelfUseCase
import com.sauerwein.booktracker.core.catalog.models.CatalogHit
import com.sauerwein.booktracker.core.catalog.models.SearchResult
import com.sauerwein.booktracker.core.catalog.usecases.SearchCatalogUseCase
import com.sauerwein.booktracker.ui.feature.addbook.FakeBookRepository
import com.sauerwein.booktracker.ui.feature.addbook.FakeCatalogRepository
import com.sauerwein.booktracker.ui.navigation.AddBookKey
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class AddBookViewModelTest {
    private val books = FakeBookRepository()
    private val catalog = FakeCatalogRepository()

    private val steppenwolf = CatalogHit("h2.a.b", BookKind.CATALOG, "Der Steppenwolf", listOf("Hermann Hesse"))
    private val stored = CatalogHit("uuid-1", BookKind.CATALOG, "Steppenwolf")
    private val notes = CatalogHit("p1", BookKind.PRIVATE, "Steppenwolf notes")

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(key: AddBookKey = AddBookKey()) =
        AddBookViewModel(key, ObserveShelfUseCase(books), SearchCatalogUseCase(catalog), AddCatalogBookUseCase(books))

    private fun TestScope.collectEffects(viewModel: AddBookViewModel): List<AddBookEffect> {
        val effects = mutableListOf<AddBookEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
        return effects
    }

    private fun AddBookViewModel.search(query: String) {
        onEvent(AddBookEvent.QueryChanged(query))
        onEvent(AddBookEvent.SearchSubmitted)
    }

    private val AddBookViewModel.rows get() = assertIs<AddBookContentState.Results>(state.value.content).rows

    @Test
    fun startsWithoutSearching() {
        val viewModel = viewModel()

        assertEquals(AddBookContentState.Start, viewModel.state.value.content)
        assertEquals(emptyList(), catalog.queries)
    }

    @Test
    fun aKeyWithTextSearchesAtOnce() {
        catalog.onSearch = { SearchResult.Found(listOf(steppenwolf)) }

        val viewModel = viewModel(AddBookKey.fresh("dune"))

        assertEquals("dune", viewModel.state.value.query)
        assertEquals(listOf("dune"), catalog.queries)
        assertEquals(1, viewModel.rows.size)
    }

    @Test
    fun showsSearchingUntilTheAnswerComes() =
        runTest {
            val answer = CompletableDeferred<SearchResult>()
            catalog.onSearch = { answer.await() }
            val viewModel = viewModel()

            viewModel.search("  Steppenwolf ")

            assertEquals(listOf("Steppenwolf"), catalog.queries)
            assertEquals(AddBookContentState.Searching, viewModel.state.value.content)

            answer.complete(SearchResult.Found(emptyList()))
            assertEquals(AddBookContentState.NoResults, viewModel.state.value.content)
        }

    @Test
    fun aBlankQueryDoesNotSearch() {
        val viewModel = viewModel()

        viewModel.search("   ")

        assertEquals(emptyList(), catalog.queries)
        assertEquals(AddBookContentState.Start, viewModel.state.value.content)
    }

    @Test
    fun failuresShowTheirStateAndTryAgainSearchesAgain() {
        val viewModel = viewModel()

        catalog.onSearch = { SearchResult.NoConnection }
        viewModel.search("Steppenwolf")
        assertEquals(AddBookContentState.Offline, viewModel.state.value.content)
        assertEquals(false, viewModel.state.value.canScan)

        catalog.onSearch = { SearchResult.Failed }
        viewModel.onEvent(AddBookEvent.TryAgainClicked)
        assertEquals(AddBookContentState.Failed, viewModel.state.value.content)
        assertEquals(listOf("Steppenwolf", "Steppenwolf"), catalog.queries)
    }

    @Test
    fun aNewerSearchWinsOverAnOlderOne() =
        runTest {
            val slow = CompletableDeferred<SearchResult>()
            catalog.onSearch = { query -> if (query == "slow") slow.await() else SearchResult.Found(listOf(notes)) }
            val viewModel = viewModel()

            viewModel.search("slow")
            viewModel.search("fast")
            slow.complete(SearchResult.Found(listOf(steppenwolf, stored)))

            assertEquals(listOf(notes), viewModel.rows.map { it.hit })
        }

    @Test
    fun ownBooksAndBooksOnTheShelfAreInYourBooks() {
        books.shelf.value = Shelf(listOf(Book(BookId("uuid-1"), BookKind.CATALOG, "Steppenwolf")), isLoaded = true)
        catalog.onSearch = { SearchResult.Found(listOf(steppenwolf, stored, notes, CatalogHit(null, null, "Google only"))) }
        val viewModel = viewModel()

        viewModel.search("Steppenwolf")

        assertEquals(
            listOf(HitRowState.Action.ADD, HitRowState.Action.IN_YOUR_BOOKS, HitRowState.Action.IN_YOUR_BOOKS, HitRowState.Action.NONE),
            viewModel.rows.map { it.action },
        )
    }

    @Test
    fun addingShowsAddingThenAddedAndAMessage() =
        runTest {
            val answer = CompletableDeferred<AddResult>()
            books.onAdd = { answer.await() }
            catalog.onSearch = { SearchResult.Found(listOf(steppenwolf)) }
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)
            viewModel.search("Steppenwolf")

            viewModel.onEvent(AddBookEvent.AddClicked(steppenwolf))
            assertEquals(HitRowState.Action.ADDING, viewModel.rows.single().action)

            answer.complete(AddResult.Added(Book(BookId("new-uuid"), BookKind.CATALOG, "Der Steppenwolf")))

            assertEquals(listOf("h2.a.b"), books.addedIds)
            assertEquals(HitRowState.Action.ADDED, viewModel.rows.single().action)
            assertEquals(listOf<AddBookEffect>(AddBookEffect.ShowAdded("Der Steppenwolf")), effects)
        }

    @Test
    fun aBookTheBackendAlreadyHasIsInYourBooksWithoutAMessage() =
        runTest {
            books.onAdd = { AddResult.AlreadyOnShelf }
            catalog.onSearch = { SearchResult.Found(listOf(steppenwolf)) }
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)
            viewModel.search("Steppenwolf")

            viewModel.onEvent(AddBookEvent.AddClicked(steppenwolf))

            assertEquals(HitRowState.Action.IN_YOUR_BOOKS, viewModel.rows.single().action)
            assertEquals(emptyList(), effects)
        }

    @Test
    fun aBookTheCatalogCannotAddOffersTheEmptyForm() =
        runTest {
            books.onAdd = { AddResult.NotAddable }
            catalog.onSearch = { SearchResult.Found(listOf(steppenwolf)) }
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)
            viewModel.search("Steppenwolf")

            viewModel.onEvent(AddBookEvent.AddClicked(steppenwolf))

            assertEquals(listOf<AddBookEffect>(AddBookEffect.ShowNotAddable), effects)
            assertEquals(HitRowState.Action.ADD, viewModel.rows.single().action)
        }

    @Test
    fun aFailedAddOffersToTryAgain() =
        runTest {
            books.onAdd = { AddResult.NoConnection }
            catalog.onSearch = { SearchResult.Found(listOf(steppenwolf)) }
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)
            viewModel.search("Steppenwolf")

            viewModel.onEvent(AddBookEvent.AddClicked(steppenwolf))
            val failed = assertIs<AddBookEffect.ShowAddFailed>(effects.single())
            assertEquals("Der Steppenwolf", failed.title)

            books.onAdd = { AddResult.Added(Book(BookId("new"), BookKind.CATALOG, "Der Steppenwolf")) }
            failed.retry()

            assertEquals(listOf("h2.a.b", "h2.a.b"), books.addedIds)
            assertEquals(HitRowState.Action.ADDED, viewModel.rows.single().action)
        }

    @Test
    fun addByHandPutsTheSearchedTextInTheTitleOrAnIsbnInTheIsbnField() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.search("Opas Gedichte")
            viewModel.onEvent(AddBookEvent.AddByHandClicked)
            viewModel.search("978-3-16-148410-0")
            viewModel.onEvent(AddBookEvent.AddByHandClicked)

            val expected =
                listOf(
                    AddBookEffect.OpenManualBook(title = "Opas Gedichte", isbn = ""),
                    AddBookEffect.OpenManualBook(title = "", isbn = "978-3-16-148410-0"),
                )
            assertEquals(expected, effects)
        }

    @Test
    fun addByHandUsesTheSearchedTextNotWhatWasTypedSince() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)
            viewModel.search("Opas Gedichte")

            viewModel.onEvent(AddBookEvent.QueryChanged("Opas Ged"))
            viewModel.onEvent(AddBookEvent.AddByHandClicked)

            assertEquals(listOf<AddBookEffect>(AddBookEffect.OpenManualBook(title = "Opas Gedichte", isbn = "")), effects)
        }

    @Test
    fun scanningComesSoon() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(AddBookEvent.ScanClicked)

            assertEquals(listOf<AddBookEffect>(AddBookEffect.ShowScanComingSoon), effects)
        }
}

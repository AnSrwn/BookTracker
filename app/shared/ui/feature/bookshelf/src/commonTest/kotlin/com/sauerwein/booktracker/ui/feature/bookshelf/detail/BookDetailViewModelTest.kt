package com.sauerwein.booktracker.ui.feature.bookshelf.detail

import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.usecases.ObserveBookUseCase
import com.sauerwein.booktracker.core.book.usecases.RefreshBookUseCase
import com.sauerwein.booktracker.ui.feature.bookshelf.FakeBookRepository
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

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailViewModelTest {
    private val momo = Book(BookId("1"), BookKind.CATALOG, "Momo")
    private val repository = FakeBookRepository().apply { shelf.value = Shelf(listOf(momo), isLoaded = true) }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = BookDetailViewModel("1", ObserveBookUseCase(repository), RefreshBookUseCase(repository))

    private fun TestScope.collectEffects(viewModel: BookDetailViewModel): List<BookDetailEffect> {
        val effects = mutableListOf<BookDetailEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
        return effects
    }

    @Test
    fun itShowsTheStoredBookAndAsksForNewerData() {
        val viewModel = viewModel()

        assertEquals(momo, viewModel.state.value.book)
        assertEquals(listOf(momo.id), repository.refreshedBooks)
    }

    @Test
    fun newerDataShowsUp() {
        val viewModel = viewModel()
        val updated = momo.copy(pageCount = 304)

        repository.shelf.value = Shelf(listOf(updated), isLoaded = true)

        assertEquals(updated, viewModel.state.value.book)
    }

    @Test
    fun aBookThatLeavesTheShelfClosesTheScreen() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            repository.shelf.value = Shelf(isLoaded = true)

            assertEquals(listOf<BookDetailEffect>(BookDetailEffect.NavigateBack), effects)
            assertEquals(momo, viewModel.state.value.book)
        }

    @Test
    fun backBecomesANavigationEffect() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(BookDetailEvent.BackClicked)

            assertEquals(listOf<BookDetailEffect>(BookDetailEffect.NavigateBack), effects)
        }
}

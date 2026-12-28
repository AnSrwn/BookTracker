package com.sauerwein.booktracker.ui.feature.addbook.manual

import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookField
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.book.models.PrivateBookDraft
import com.sauerwein.booktracker.core.book.models.SaveResult
import com.sauerwein.booktracker.core.book.usecases.CreatePrivateBookUseCase
import com.sauerwein.booktracker.ui.feature.addbook.FakeBookRepository
import com.sauerwein.booktracker.ui.navigation.ManualBookKey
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ManualBookViewModelTest {
    private val books = FakeBookRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(key: ManualBookKey = ManualBookKey()) = ManualBookViewModel(key, CreatePrivateBookUseCase(books))

    private fun TestScope.collectEffects(viewModel: ManualBookViewModel): List<ManualBookEffect> {
        val effects = mutableListOf<ManualBookEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
        return effects
    }

    @Test
    fun theKeyFillsTheFormAndSaysWhere() {
        assertEquals(PrefillState.NONE, viewModel().state.value.prefill)

        val fromText = viewModel(ManualBookKey(title = "Opas Gedichte")).state.value
        assertEquals("Opas Gedichte", fromText.title)
        assertEquals(PrefillState.TITLE, fromText.prefill)

        val fromIsbn = viewModel(ManualBookKey(isbn = "9783161484100")).state.value
        assertEquals("9783161484100", fromIsbn.isbn)
        assertEquals("", fromIsbn.title)
        assertEquals(PrefillState.ISBN, fromIsbn.prefill)
    }

    @Test
    fun anEmptyTitleIsNotSent() {
        val viewModel = viewModel()

        viewModel.onEvent(ManualBookEvent.SaveClicked)

        assertEquals(setOf(BookField.TITLE), viewModel.state.value.errors)
        assertEquals(emptyList(), books.drafts)
    }

    @Test
    fun wrongIsbnYearAndPagesAreMarkedBeforeSending() {
        val viewModel = viewModel(ManualBookKey(title = "x"))

        viewModel.onEvent(ManualBookEvent.IsbnChanged("9783161484101"))
        viewModel.onEvent(ManualBookEvent.YearChanged("19a4"))
        viewModel.onEvent(ManualBookEvent.PagesChanged("0"))
        viewModel.onEvent(ManualBookEvent.SaveClicked)

        assertEquals(setOf(BookField.ISBN, BookField.PUBLICATION_YEAR, BookField.PAGE_COUNT), viewModel.state.value.errors)
        assertEquals(emptyList(), books.drafts)
    }

    @Test
    fun typingInAFieldTakesItsErrorAway() {
        val viewModel = viewModel()
        viewModel.onEvent(ManualBookEvent.SaveClicked)

        viewModel.onEvent(ManualBookEvent.TitleChanged("F"))

        assertEquals(emptySet(), viewModel.state.value.errors)
    }

    @Test
    fun savingSendsTheTrimmedValuesAndOpensTheBook() =
        runTest {
            val answer = CompletableDeferred<SaveResult>()
            books.onSave = { answer.await() }
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(ManualBookEvent.TitleChanged(" Family recipes "))
            viewModel.onEvent(ManualBookEvent.AuthorChanged(0, " Oma "))
            viewModel.onEvent(ManualBookEvent.AnotherAuthorClicked)
            viewModel.onEvent(ManualBookEvent.AnotherAuthorClicked)
            viewModel.onEvent(ManualBookEvent.AuthorChanged(2, "Opa"))
            viewModel.onEvent(ManualBookEvent.PagesChanged("120"))
            viewModel.onEvent(ManualBookEvent.LanguageClicked)
            assertTrue(viewModel.state.value.isLanguagePickerOpen)
            viewModel.onEvent(ManualBookEvent.LanguageSelected("de"))
            viewModel.onEvent(ManualBookEvent.SaveClicked)

            assertTrue(viewModel.state.value.saving)
            assertEquals(false, viewModel.state.value.isLanguagePickerOpen)

            answer.complete(SaveResult.Saved(Book(BookId("b1"), BookKind.PRIVATE, "Family recipes")))

            val expected = PrivateBookDraft(title = "Family recipes", authors = listOf("Oma", "Opa"), pageCount = 120, language = "de")
            assertEquals(listOf(expected), books.drafts)
            assertEquals(false, viewModel.state.value.saving)
            assertEquals(listOf<ManualBookEffect>(ManualBookEffect.OpenSavedBook(BookId("b1"), "Family recipes")), effects)
        }

    @Test
    fun fieldsTheBackendRejectsAreMarked() {
        books.onSave = { SaveResult.Invalid(setOf(BookField.LANGUAGE)) }
        val viewModel = viewModel(ManualBookKey(title = "x"))

        viewModel.onEvent(ManualBookEvent.SaveClicked)

        assertEquals(setOf(BookField.LANGUAGE), viewModel.state.value.errors)
    }

    @Test
    fun aFailedSaveOffersToTryAgain() =
        runTest {
            books.onSave = { SaveResult.NoConnection }
            val viewModel = viewModel(ManualBookKey(title = "x"))
            val effects = collectEffects(viewModel)

            viewModel.onEvent(ManualBookEvent.SaveClicked)
            val failed = assertIs<ManualBookEffect.ShowSaveFailed>(effects.single())

            books.onSave = { SaveResult.Saved(Book(BookId("b1"), BookKind.PRIVATE, "x")) }
            failed.retry()

            assertEquals(2, books.drafts.size)
            assertEquals(ManualBookEffect.OpenSavedBook(BookId("b1"), "x"), effects.last())
        }

    @Test
    fun backGoesBack() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(ManualBookEvent.BackClicked)

            assertEquals(listOf<ManualBookEffect>(ManualBookEffect.NavigateBack), effects)
        }
}

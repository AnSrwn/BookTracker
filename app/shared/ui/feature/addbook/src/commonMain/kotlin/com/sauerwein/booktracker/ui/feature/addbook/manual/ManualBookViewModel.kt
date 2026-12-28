package com.sauerwein.booktracker.ui.feature.addbook.manual

import androidx.lifecycle.viewModelScope
import com.sauerwein.booktracker.core.book.isValidIsbn
import com.sauerwein.booktracker.core.book.models.BookField
import com.sauerwein.booktracker.core.book.models.PrivateBookDraft
import com.sauerwein.booktracker.core.book.models.SaveResult
import com.sauerwein.booktracker.core.book.usecases.CreatePrivateBookUseCase
import com.sauerwein.booktracker.ui.common.ScreenViewModel
import com.sauerwein.booktracker.ui.navigation.ManualBookKey
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class ManualBookViewModel(
    @InjectedParam key: ManualBookKey,
    private val createPrivateBook: CreatePrivateBookUseCase,
) : ScreenViewModel<ManualBookState, ManualBookEvent, ManualBookEffect>(initialState(key)) {
    override fun onEvent(event: ManualBookEvent) {
        when (event) {
            is ManualBookEvent.TitleChanged -> {
                edit(BookField.TITLE) { copy(title = event.text) }
            }

            is ManualBookEvent.AuthorChanged -> {
                edit(BookField.AUTHORS) { copy(authors = authors.toMutableList().also { it[event.index] = event.text }) }
            }

            ManualBookEvent.AnotherAuthorClicked -> {
                updateState { copy(authors = authors + "") }
            }

            is ManualBookEvent.IsbnChanged -> {
                edit(BookField.ISBN) { copy(isbn = event.text) }
            }

            is ManualBookEvent.YearChanged -> {
                edit(BookField.PUBLICATION_YEAR) { copy(year = event.text) }
            }

            is ManualBookEvent.PagesChanged -> {
                edit(BookField.PAGE_COUNT) { copy(pages = event.text) }
            }

            is ManualBookEvent.PublisherChanged -> {
                edit(BookField.PUBLISHER) { copy(publisher = event.text) }
            }

            ManualBookEvent.LanguageClicked -> {
                updateState { copy(isLanguagePickerOpen = true) }
            }

            is ManualBookEvent.LanguageSelected -> {
                edit(BookField.LANGUAGE) { copy(language = event.code, isLanguagePickerOpen = false) }
            }

            ManualBookEvent.LanguagePickerDismissed -> {
                updateState { copy(isLanguagePickerOpen = false) }
            }

            ManualBookEvent.SaveClicked -> {
                save()
            }

            ManualBookEvent.BackClicked -> {
                sendEffect(ManualBookEffect.NavigateBack)
            }
        }
    }

    /** Typing in a field takes its error away. */
    private fun edit(
        field: BookField,
        change: ManualBookState.() -> ManualBookState,
    ) {
        updateState { change().copy(errors = errors - field) }
    }

    private fun save() {
        val state = state.value
        if (state.saving) return

        val errors = state.check()
        if (errors.isNotEmpty()) {
            updateState { copy(errors = errors) }
            return
        }

        updateState { copy(saving = true) }

        viewModelScope.launch {
            val result = createPrivateBook(state.toDraft())
            updateState { copy(saving = false) }

            when (result) {
                is SaveResult.Saved -> sendEffect(ManualBookEffect.OpenSavedBook(result.book.id, result.book.title))
                is SaveResult.Invalid -> updateState { copy(errors = result.fields) }
                SaveResult.NoConnection, SaveResult.Failed -> sendEffect(ManualBookEffect.ShowSaveFailed(retry = ::save))
            }
        }
    }

    private fun ManualBookState.check(): Set<BookField> =
        buildSet {
            if (title.isBlank()) add(BookField.TITLE)
            if (isbn.isNotBlank() && !isValidIsbn(isbn)) add(BookField.ISBN)
            if (year.isNotBlank() && year.trim().toIntOrNull() == null) add(BookField.PUBLICATION_YEAR)
            if (pages.isNotBlank() && (pages.trim().toIntOrNull() ?: 0) <= 0) add(BookField.PAGE_COUNT)
        }

    private fun ManualBookState.toDraft() =
        PrivateBookDraft(
            title = title.trim(),
            authors = authors.map { it.trim() }.filter { it.isNotEmpty() },
            publisher = publisher.trim().ifEmpty { null },
            isbn = isbn.trim().ifEmpty { null },
            publicationYear = year.trim().toIntOrNull(),
            pageCount = pages.trim().toIntOrNull(),
            language = language.ifEmpty { null },
        )

    private companion object {
        fun initialState(key: ManualBookKey) =
            ManualBookState(
                title = key.title,
                isbn = key.isbn,
                prefill =
                    when {
                        key.isbn.isNotBlank() -> PrefillState.ISBN
                        key.title.isNotBlank() -> PrefillState.TITLE
                        else -> PrefillState.NONE
                    },
            )
    }
}

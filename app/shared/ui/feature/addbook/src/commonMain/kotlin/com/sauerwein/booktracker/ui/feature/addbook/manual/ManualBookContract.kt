package com.sauerwein.booktracker.ui.feature.addbook.manual

import com.sauerwein.booktracker.core.book.models.BookField
import com.sauerwein.booktracker.core.book.models.BookId

/** The fields hold the typed text; it is checked on save. */
data class ManualBookState(
    val title: String = "",
    /** At least one field, maybe blank. */
    val authors: List<String> = listOf(""),
    val isbn: String = "",
    val year: String = "",
    val pages: String = "",
    val publisher: String = "",
    /** Language code such as `de`; empty while not set. */
    val language: String = "",
    val prefill: PrefillState = PrefillState.NONE,
    val errors: Set<BookField> = emptySet(),
    val saving: Boolean = false,
    val isLanguagePickerOpen: Boolean = false,
)

/** Which field the search text was put in, so the form can say so. */
enum class PrefillState { NONE, TITLE, ISBN }

sealed interface ManualBookEvent {
    data class TitleChanged(
        val text: String,
    ) : ManualBookEvent

    data class AuthorChanged(
        val index: Int,
        val text: String,
    ) : ManualBookEvent

    data object AnotherAuthorClicked : ManualBookEvent

    data class IsbnChanged(
        val text: String,
    ) : ManualBookEvent

    data class YearChanged(
        val text: String,
    ) : ManualBookEvent

    data class PagesChanged(
        val text: String,
    ) : ManualBookEvent

    data class PublisherChanged(
        val text: String,
    ) : ManualBookEvent

    data object LanguageClicked : ManualBookEvent

    /** [code] is empty for "Not set". */
    data class LanguageSelected(
        val code: String,
    ) : ManualBookEvent

    data object LanguagePickerDismissed : ManualBookEvent

    data object SaveClicked : ManualBookEvent

    data object BackClicked : ManualBookEvent
}

sealed interface ManualBookEffect {
    /** The book is on the shelf; the form gives way to its detail. */
    data class OpenSavedBook(
        val id: BookId,
        val title: String,
    ) : ManualBookEffect

    /** [retry] saves again. */
    data class ShowSaveFailed(
        val retry: () -> Unit,
    ) : ManualBookEffect

    data object NavigateBack : ManualBookEffect
}

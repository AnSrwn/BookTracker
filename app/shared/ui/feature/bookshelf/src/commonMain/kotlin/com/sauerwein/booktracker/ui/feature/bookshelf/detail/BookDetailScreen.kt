package com.sauerwein.booktracker.ui.feature.bookshelf.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.ui.common.languageName
import com.sauerwein.booktracker.ui.designsystem.component.BodyText
import com.sauerwein.booktracker.ui.designsystem.component.BookCover
import com.sauerwein.booktracker.ui.designsystem.component.CoverSize
import com.sauerwein.booktracker.ui.designsystem.component.DetailRow
import com.sauerwein.booktracker.ui.designsystem.component.ListDivider
import com.sauerwein.booktracker.ui.designsystem.component.ListGroup
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.ScreenTopBar
import com.sauerwein.booktracker.ui.designsystem.component.StatusBadge
import com.sauerwein.booktracker.ui.designsystem.component.TextTone
import com.sauerwein.booktracker.ui.designsystem.component.TitleText
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.Res
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.book_detail_isbn
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.book_detail_language
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.book_detail_pages
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.book_detail_published
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.book_detail_publisher
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.book_private
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.texts_language
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BookDetailScreen(
    state: BookDetailState,
    onEvent: (BookDetailEvent) -> Unit,
) {
    ScreenScaffold(
        // Without a title: it stands large below the cover
        topBar = { ScreenTopBar(title = "", onBack = { onEvent(BookDetailEvent.BackClicked) }) },
    ) { padding ->
        val book = state.book ?: return@ScreenScaffold

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
                    .padding(Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.section),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BookCover(book.coverUrl, size = CoverSize.DETAIL)

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs), horizontalAlignment = Alignment.CenterHorizontally) {
                TitleText(book.title, textAlign = TextAlign.Center)
                if (book.authors.isNotEmpty()) {
                    BodyText(book.authors.joinToString(), tone = TextTone.MUTED, textAlign = TextAlign.Center)
                }
            }

            if (book.kind == BookKind.PRIVATE) StatusBadge(stringResource(Res.string.book_private))

            BookFacts(book)
        }
    }
}

@Composable
private fun BookFacts(book: Book) {
    val textsLanguage = stringResource(Res.string.texts_language)
    val facts =
        listOf(
            Res.string.book_detail_publisher to book.publisher,
            Res.string.book_detail_published to book.publicationYear?.toString(),
            Res.string.book_detail_pages to book.pageCount?.toString(),
            Res.string.book_detail_language to book.language?.let { languageName(it, textsLanguage) },
            Res.string.book_detail_isbn to book.isbn,
        ).filter { (_, value) -> value != null }

    if (facts.isEmpty()) return

    ListGroup {
        facts.forEachIndexed { index, (label, value) ->
            if (index > 0) ListDivider()
            DetailRow(stringResource(label), value.orEmpty())
        }
    }
}

private val previewBook =
    Book(
        id = BookId("1"),
        kind = BookKind.CATALOG,
        title = "Der Steppenwolf",
        authors = listOf("Hermann Hesse"),
        publisher = "Suhrkamp",
        publicationYear = 1974,
        pageCount = 288,
        language = "de",
        isbn = "9783161484100",
    )

@ThemePreviews
@Composable
private fun BookDetailScreenPreview() = ScreenPreview { BookDetailScreen(BookDetailState(previewBook), onEvent = {}) }

@ThemePreviews
@Composable
private fun BookDetailScreenPrivateTitleOnlyPreview() =
    ScreenPreview {
        BookDetailScreen(BookDetailState(Book(BookId("2"), BookKind.PRIVATE, "Family recipes")), onEvent = {})
    }

@ThemePreviews
@Composable
private fun BookDetailScreenLoadingPreview() = ScreenPreview { BookDetailScreen(BookDetailState(), onEvent = {}) }

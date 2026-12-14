package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.book.models.SortOrder
import com.sauerwein.booktracker.ui.designsystem.component.BookRow
import com.sauerwein.booktracker.ui.designsystem.component.IconSet
import com.sauerwein.booktracker.ui.designsystem.component.LoadingState
import com.sauerwein.booktracker.ui.designsystem.component.MessageAction
import com.sauerwein.booktracker.ui.designsystem.component.MessageState
import com.sauerwein.booktracker.ui.designsystem.component.PullToRefresh
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.ScreenTopBar
import com.sauerwein.booktracker.ui.designsystem.component.SearchField
import com.sauerwein.booktracker.ui.designsystem.component.TopBarMenu
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.Res
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.book_private
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_count
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_empty_action
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_empty_text
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_empty_title
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_failed_action
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_failed_text
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_failed_title
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_loading
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_no_match_action
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_no_match_text
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_no_match_title
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_search
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_sort
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_sort_author
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_sort_recently_added
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_sort_title
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_sort_title_option
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_subtitle
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_title
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BookshelfScreen(
    state: BookshelfState,
    onEvent: (BookshelfEvent) -> Unit,
) {
    val content = state.content

    ScreenScaffold(topBar = { BookshelfTopBar(content, onEvent) }) { padding ->
        val direction = LocalLayoutDirection.current
        val bottom = padding.calculateBottomPadding()

        Column(
            Modifier
                .fillMaxSize()
                .padding(
                    start = padding.calculateStartPadding(direction),
                    top = padding.calculateTopPadding(),
                    end = padding.calculateEndPadding(direction),
                )
                // Ends above the keyboard. The contents add the bottom padding themselves, so it is not counted twice.
                .consumeWindowInsets(PaddingValues(bottom = bottom))
                .imePadding(),
        ) {
            if (content is BookshelfContentState.Loading || content is BookshelfContentState.Books) {
                SearchField(
                    query = state.query,
                    onQueryChange = { onEvent(BookshelfEvent.QueryChanged(it)) },
                    placeholder = stringResource(Res.string.bookshelf_search),
                    modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xs),
                )
            }

            when (content) {
                BookshelfContentState.Starting -> {}

                BookshelfContentState.Loading -> {
                    LoadingState(Modifier.padding(bottom = bottom), stringResource(Res.string.bookshelf_loading))
                }

                BookshelfContentState.Failed -> {
                    FailedMessage(onEvent, Modifier.padding(bottom = bottom))
                }

                BookshelfContentState.Empty -> {
                    PullToRefresh(state.isPulling, onRefresh = { onEvent(BookshelfEvent.Pulled) }) {
                        EmptyMessage(onEvent, Modifier.padding(bottom = bottom))
                    }
                }

                is BookshelfContentState.Books -> {
                    PullToRefresh(state.isPulling, onRefresh = { onEvent(BookshelfEvent.Pulled) }) {
                        BookList(
                            content = content,
                            onEvent = onEvent,
                            padding = PaddingValues(Spacing.screen, Spacing.xs, Spacing.screen, bottom + Spacing.screen),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BookshelfTopBar(
    content: BookshelfContentState,
    onEvent: (BookshelfEvent) -> Unit,
) {
    val title = stringResource(Res.string.bookshelf_title)

    if (content !is BookshelfContentState.Books) {
        ScreenTopBar(title)
        return
    }

    val options = SortOrder.entries.map { it.label() }
    val count = pluralStringResource(Res.plurals.bookshelf_count, content.total, content.total)

    ScreenTopBar(
        title = title,
        subtitle = stringResource(Res.string.bookshelf_subtitle, count, content.sortOrder.label()),
        menu =
            TopBarMenu(
                icon = IconSet.Sort,
                label = stringResource(Res.string.bookshelf_sort),
                title = stringResource(Res.string.bookshelf_sort_title),
                options = options,
                selectedIndex = content.sortOrder.ordinal,
                onSelect = { onEvent(BookshelfEvent.SortOrderSelected(SortOrder.entries[it])) },
            ),
    )
}

@Composable
private fun SortOrder.label(): String =
    when (this) {
        SortOrder.RECENTLY_ADDED -> stringResource(Res.string.bookshelf_sort_recently_added)
        SortOrder.TITLE -> stringResource(Res.string.bookshelf_sort_title_option)
        SortOrder.AUTHOR -> stringResource(Res.string.bookshelf_sort_author)
    }

@Composable
private fun BookList(
    content: BookshelfContentState.Books,
    onEvent: (BookshelfEvent) -> Unit,
    padding: PaddingValues,
) {
    // Another order or search is a new list, which starts at the top
    val listState = key(content.sortOrder, content.query) { rememberLazyListState() }

    // The list keeps its first visible row in place, so a new book above it would stay out of sight
    DisposableEffect(content.matches) {
        val isAtTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        if (isAtTop) listState.requestScrollToItem(0)

        onDispose {}
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(Spacing.list),
    ) {
        if (content.matches.isEmpty()) item { NoMatchMessage(content.query, onEvent) }

        items(content.matches, key = { it.id.value }) { book ->
            BookRow(
                title = book.title,
                author = book.authors.joinToString().ifEmpty { null },
                coverUrl = book.coverUrl,
                onClick = { onEvent(BookshelfEvent.BookClicked(book.id)) },
                badge = if (book.kind == BookKind.PRIVATE) stringResource(Res.string.book_private) else null,
            )
        }
    }
}

@Composable
private fun EmptyMessage(
    onEvent: (BookshelfEvent) -> Unit,
    modifier: Modifier,
) {
    MessageState(
        title = stringResource(Res.string.bookshelf_empty_title),
        text = stringResource(Res.string.bookshelf_empty_text),
        modifier = modifier,
        action = MessageAction(stringResource(Res.string.bookshelf_empty_action), onClick = { onEvent(BookshelfEvent.AddBookClicked) }),
    )
}

@Composable
private fun FailedMessage(
    onEvent: (BookshelfEvent) -> Unit,
    modifier: Modifier,
) {
    MessageState(
        title = stringResource(Res.string.bookshelf_failed_title),
        text = stringResource(Res.string.bookshelf_failed_text),
        modifier = modifier,
        action = MessageAction(stringResource(Res.string.bookshelf_failed_action), onClick = { onEvent(BookshelfEvent.TryAgainClicked) }),
    )
}

@Composable
private fun NoMatchMessage(
    query: String,
    onEvent: (BookshelfEvent) -> Unit,
) {
    MessageState(
        title = stringResource(Res.string.bookshelf_no_match_title, query),
        text = stringResource(Res.string.bookshelf_no_match_text),
        modifier = Modifier.padding(top = Spacing.xxl),
        showIllustration = false,
        action =
            MessageAction(
                label = stringResource(Res.string.bookshelf_no_match_action),
                onClick = { onEvent(BookshelfEvent.SearchAllBooksClicked) },
                isPrimary = false,
            ),
        isInList = true,
    )
}

private val previewBooks =
    BookshelfContentState.Books(
        total = 3,
        sortOrder = SortOrder.RECENTLY_ADDED,
        query = "",
        matches =
            listOf(
                Book(BookId("1"), BookKind.CATALOG, "Der Steppenwolf", authors = listOf("Hermann Hesse")),
                Book(BookId("2"), BookKind.PRIVATE, "Family recipes"),
                Book(BookId("3"), BookKind.CATALOG, "Good Omens", authors = listOf("Terry Pratchett", "Neil Gaiman")),
            ),
    )

@ThemePreviews
@Composable
private fun BookshelfScreenBooksPreview() = ScreenPreview { BookshelfScreen(BookshelfState(previewBooks), onEvent = {}) }

@ThemePreviews
@Composable
private fun BookshelfScreenRefreshingPreview() =
    ScreenPreview { BookshelfScreen(BookshelfState(previewBooks, isPulling = true), onEvent = {}) }

@ThemePreviews
@Composable
private fun BookshelfScreenNoMatchPreview() =
    ScreenPreview {
        val content = previewBooks.copy(query = "Dune", matches = emptyList())
        BookshelfScreen(BookshelfState(content, query = "Dune"), onEvent = {})
    }

@ThemePreviews
@Composable
private fun BookshelfScreenStartingPreview() = ScreenPreview { BookshelfScreen(BookshelfState(), onEvent = {}) }

@ThemePreviews
@Composable
private fun BookshelfScreenLoadingPreview() = ScreenPreview { BookshelfScreen(BookshelfState(BookshelfContentState.Loading), onEvent = {}) }

@ThemePreviews
@Composable
private fun BookshelfScreenFailedPreview() = ScreenPreview { BookshelfScreen(BookshelfState(BookshelfContentState.Failed), onEvent = {}) }

@ThemePreviews
@Composable
private fun BookshelfScreenEmptyPreview() = ScreenPreview { BookshelfScreen(BookshelfState(BookshelfContentState.Empty), onEvent = {}) }

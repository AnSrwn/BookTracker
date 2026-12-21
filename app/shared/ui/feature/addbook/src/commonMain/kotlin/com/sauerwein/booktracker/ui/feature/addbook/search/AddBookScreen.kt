package com.sauerwein.booktracker.ui.feature.addbook.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.catalog.models.CatalogHit
import com.sauerwein.booktracker.ui.common.languageName
import com.sauerwein.booktracker.ui.designsystem.component.BookResultRow
import com.sauerwein.booktracker.ui.designsystem.component.CaptionText
import com.sauerwein.booktracker.ui.designsystem.component.IconSet
import com.sauerwein.booktracker.ui.designsystem.component.InlineButton
import com.sauerwein.booktracker.ui.designsystem.component.LoadingState
import com.sauerwein.booktracker.ui.designsystem.component.MessageAction
import com.sauerwein.booktracker.ui.designsystem.component.MessageState
import com.sauerwein.booktracker.ui.designsystem.component.PromptCard
import com.sauerwein.booktracker.ui.designsystem.component.ResultAction
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.ScreenTopBar
import com.sauerwein.booktracker.ui.designsystem.component.SearchField
import com.sauerwein.booktracker.ui.designsystem.component.SearchFieldAction
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import com.sauerwein.booktracker.ui.feature.addbook.resources.Res
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_add
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_add_by_hand
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_added
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_adding
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_failed_text
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_failed_title
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_in_your_books
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_no_results_text
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_no_results_title
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_not_right
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_offline_text
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_offline_title
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_private
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_result_count
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_scan
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_scan_card_text
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_scan_card_title
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_search_label
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_searching
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_start_hint
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_title
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_try_again
import com.sauerwein.booktracker.ui.feature.addbook.resources.texts_language
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AddBookScreen(
    state: AddBookState,
    onEvent: (AddBookEvent) -> Unit,
) {
    ScreenScaffold(
        topBar = { ScreenTopBar(title = stringResource(Res.string.add_book_title)) },
    ) { padding ->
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
            SearchField(
                query = state.query,
                onQueryChange = { onEvent(AddBookEvent.QueryChanged(it)) },
                placeholder = stringResource(Res.string.add_book_search_label),
                modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xs),
                onSearch = { onEvent(AddBookEvent.SearchSubmitted) },
                action =
                    SearchFieldAction(
                        icon = IconSet.Scan,
                        contentDescription = stringResource(Res.string.add_book_scan),
                        onClick = { onEvent(AddBookEvent.ScanClicked) },
                        enabled = state.canScan,
                    ),
            )

            Content(state, onEvent, PaddingValues(Spacing.screen, Spacing.xs, Spacing.screen, bottom + Spacing.screen))
        }
    }
}

@Composable
private fun Content(
    state: AddBookState,
    onEvent: (AddBookEvent) -> Unit,
    padding: PaddingValues,
) {
    val messageModifier = Modifier.padding(padding)

    when (val content = state.content) {
        AddBookContentState.Start -> {
            StartContent(state, onEvent, padding)
        }

        AddBookContentState.Searching -> {
            LoadingState(messageModifier, stringResource(Res.string.add_book_searching))
        }

        is AddBookContentState.Results -> {
            Results(content, onEvent, padding)
        }

        AddBookContentState.NoResults -> {
            MessageState(
                title = stringResource(Res.string.add_book_no_results_title),
                text = stringResource(Res.string.add_book_no_results_text),
                modifier = messageModifier,
                action =
                    MessageAction(
                        stringResource(Res.string.add_book_add_by_hand),
                        onClick = { onEvent(AddBookEvent.AddByHandClicked) },
                    ),
            )
        }

        AddBookContentState.Offline -> {
            MessageState(
                title = stringResource(Res.string.add_book_offline_title),
                text = stringResource(Res.string.add_book_offline_text),
                modifier = messageModifier,
                action = MessageAction(stringResource(Res.string.add_book_try_again), onClick = { onEvent(AddBookEvent.TryAgainClicked) }),
            )
        }

        AddBookContentState.Failed -> {
            MessageState(
                title = stringResource(Res.string.add_book_failed_title),
                text = stringResource(Res.string.add_book_failed_text),
                modifier = messageModifier,
                action = MessageAction(stringResource(Res.string.add_book_try_again), onClick = { onEvent(AddBookEvent.TryAgainClicked) }),
            )
        }
    }
}

@Composable
private fun StartContent(
    state: AddBookState,
    onEvent: (AddBookEvent) -> Unit,
    padding: PaddingValues,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(padding), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        PromptCard(
            title = stringResource(Res.string.add_book_scan_card_title),
            text = stringResource(Res.string.add_book_scan_card_text),
            buttonLabel = stringResource(Res.string.add_book_scan),
            onClick = { onEvent(AddBookEvent.ScanClicked) },
            icon = IconSet.Scan,
            enabled = state.canScan,
        )
        CaptionText(stringResource(Res.string.add_book_start_hint))
    }
}

@Composable
private fun Results(
    content: AddBookContentState.Results,
    onEvent: (AddBookEvent) -> Unit,
    padding: PaddingValues,
) {
    val textsLanguage = stringResource(Res.string.texts_language)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(Spacing.list),
    ) {
        item {
            CaptionText(pluralStringResource(Res.plurals.add_book_result_count, content.rows.size, content.rows.size))
        }

        // The same book can come back twice, e.g. as a catalog book and as an own private copy, so ids are not unique
        itemsIndexed(content.rows, key = { index, row -> "$index:${row.hit.id}" }) { _, row ->
            BookResultRow(
                title = row.hit.title,
                meta = metaLine(row.hit, textsLanguage),
                coverUrl = row.hit.coverUrl,
                action = row.resultAction(onEvent),
                badge = if (row.hit.kind == BookKind.PRIVATE) stringResource(Res.string.add_book_private) else null,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xxs, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CaptionText(stringResource(Res.string.add_book_not_right))
                InlineButton(stringResource(Res.string.add_book_add_by_hand), onClick = { onEvent(AddBookEvent.AddByHandClicked) })
            }
        }
    }
}

/** "Hermann Hesse · 1974 · German"; parts the hit does not have are left out. */
private fun metaLine(
    hit: CatalogHit,
    textsLanguage: String,
): String? =
    listOfNotNull(
        hit.authors.joinToString().ifEmpty { null },
        hit.publicationYear?.toString(),
        hit.language?.let { languageName(it, textsLanguage) },
        // A no-break space keeps the dot at the end of a line, never at the start of the next
    ).joinToString("\u00A0· ").ifEmpty { null }

@Composable
private fun HitRowState.resultAction(onEvent: (AddBookEvent) -> Unit): ResultAction? =
    when (action) {
        HitRowState.Action.ADD -> {
            ResultAction.Add(
                stringResource(Res.string.add_book_add),
                onClick = { onEvent(AddBookEvent.AddClicked(hit)) },
            )
        }

        HitRowState.Action.ADDING -> {
            ResultAction.Adding(stringResource(Res.string.add_book_adding))
        }

        HitRowState.Action.ADDED -> {
            ResultAction.Done(stringResource(Res.string.add_book_added))
        }

        HitRowState.Action.IN_YOUR_BOOKS -> {
            ResultAction.Done(stringResource(Res.string.add_book_in_your_books))
        }

        HitRowState.Action.NONE -> {
            null
        }
    }

private val previewRows =
    listOf(
        HitRowState(
            CatalogHit("1", BookKind.CATALOG, "Der Steppenwolf", listOf("Hermann Hesse"), publicationYear = 1974, language = "de"),
            HitRowState.Action.ADD,
        ),
        HitRowState(
            CatalogHit("2", BookKind.CATALOG, "Steppenwolf", listOf("Hermann Hesse"), publicationYear = 2012, language = "en"),
            HitRowState.Action.ADDING,
        ),
        HitRowState(CatalogHit("3", BookKind.PRIVATE, "Steppenwolf notes"), HitRowState.Action.IN_YOUR_BOOKS),
        HitRowState(
            CatalogHit("4", BookKind.CATALOG, "Der Steppenwolf", listOf("Hermann Hesse"), publicationYear = 1927, language = "de"),
            HitRowState.Action.ADDED,
        ),
    )

@ThemePreviews
@Composable
private fun AddBookScreenStartPreview() = ScreenPreview { AddBookScreen(AddBookState(), onEvent = {}) }

@ThemePreviews
@Composable
private fun AddBookScreenSearchingPreview() =
    ScreenPreview { AddBookScreen(AddBookState("Steppenwolf", AddBookContentState.Searching), onEvent = {}) }

@ThemePreviews
@Composable
private fun AddBookScreenResultsPreview() =
    ScreenPreview { AddBookScreen(AddBookState("Steppenwolf", AddBookContentState.Results(previewRows)), onEvent = {}) }

@ThemePreviews
@Composable
private fun AddBookScreenNoResultsPreview() =
    ScreenPreview { AddBookScreen(AddBookState("Opas Gedichte", AddBookContentState.NoResults), onEvent = {}) }

@ThemePreviews
@Composable
private fun AddBookScreenOfflinePreview() =
    ScreenPreview {
        AddBookScreen(AddBookState("Steppenwolf", AddBookContentState.Offline), onEvent = {})
    }

@ThemePreviews
@Composable
private fun AddBookScreenFailedPreview() =
    ScreenPreview {
        AddBookScreen(AddBookState("Steppenwolf", AddBookContentState.Failed), onEvent = {})
    }

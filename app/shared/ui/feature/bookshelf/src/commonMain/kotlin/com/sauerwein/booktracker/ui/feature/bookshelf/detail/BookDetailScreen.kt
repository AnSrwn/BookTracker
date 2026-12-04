package com.sauerwein.booktracker.ui.feature.bookshelf.detail

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.designsystem.PlaceholderScreen
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.Res
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.book_detail_body
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.book_detail_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BookDetailScreen(onEvent: (BookDetailEvent) -> Unit) {
    PlaceholderScreen(
        title = stringResource(Res.string.book_detail_title),
        body = stringResource(Res.string.book_detail_body),
        onBack = { onEvent(BookDetailEvent.BackClicked) },
    )
}

@ThemePreviews
@Composable
private fun BookDetailScreenPreview() = ScreenPreview { BookDetailScreen(onEvent = {}) }

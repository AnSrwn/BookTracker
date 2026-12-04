package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.designsystem.PlaceholderScreen
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.Res
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_body
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_open_sample
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BookshelfScreen(onEvent: (BookshelfEvent) -> Unit) {
    PlaceholderScreen(
        title = stringResource(Res.string.bookshelf_title),
        body = stringResource(Res.string.bookshelf_body),
        actionLabel = stringResource(Res.string.bookshelf_open_sample),
        onAction = { onEvent(BookshelfEvent.OpenSampleBookClicked) },
    )
}

@ThemePreviews
@Composable
private fun BookshelfScreenPreview() = ScreenPreview { BookshelfScreen(onEvent = {}) }

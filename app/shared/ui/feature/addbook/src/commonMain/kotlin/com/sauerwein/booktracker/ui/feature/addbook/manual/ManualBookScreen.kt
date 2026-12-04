package com.sauerwein.booktracker.ui.feature.addbook.manual

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.designsystem.PlaceholderScreen
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.feature.addbook.resources.Res
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_body
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ManualBookScreen(onEvent: (ManualBookEvent) -> Unit) {
    PlaceholderScreen(
        title = stringResource(Res.string.manual_book_title),
        body = stringResource(Res.string.manual_book_body),
        onBack = { onEvent(ManualBookEvent.BackClicked) },
    )
}

@ThemePreviews
@Composable
private fun ManualBookScreenPreview() = ScreenPreview { ManualBookScreen(onEvent = {}) }

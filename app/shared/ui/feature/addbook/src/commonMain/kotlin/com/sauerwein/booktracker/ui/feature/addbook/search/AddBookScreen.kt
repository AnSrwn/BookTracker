package com.sauerwein.booktracker.ui.feature.addbook.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.component.InputAction
import com.sauerwein.booktracker.ui.designsystem.component.InputField
import com.sauerwein.booktracker.ui.designsystem.component.PrimaryButton
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.ScreenTopBar
import com.sauerwein.booktracker.ui.designsystem.component.TertiaryButton
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import com.sauerwein.booktracker.ui.feature.addbook.resources.Res
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_manual
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_scan
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_search
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_search_label
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AddBookScreen(
    state: AddBookState,
    onEvent: (AddBookEvent) -> Unit,
) {
    ScreenScaffold(
        topBar = { ScreenTopBar(title = stringResource(Res.string.add_book_title)) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            InputField(
                value = state.query,
                onValueChange = { onEvent(AddBookEvent.QueryChanged(it)) },
                label = stringResource(Res.string.add_book_search_label),
                action = InputAction.SEARCH,
                onAction = { onEvent(AddBookEvent.SearchSubmitted) },
                modifier = Modifier.fillMaxWidth(),
            )
            PrimaryButton(
                text = stringResource(Res.string.add_book_search),
                onClick = { onEvent(AddBookEvent.SearchSubmitted) },
                enabled = state.canSearch,
                modifier = Modifier.fillMaxWidth(),
            )
            // Scanning comes with the scan step of the roadmap
            TertiaryButton(
                text = stringResource(Res.string.add_book_scan),
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
            )
            TertiaryButton(
                text = stringResource(Res.string.add_book_manual),
                onClick = { onEvent(AddBookEvent.AddManuallyClicked) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun AddBookScreenEmptyPreview() = ScreenPreview { AddBookScreen(AddBookState(), onEvent = {}) }

@ThemePreviews
@Composable
private fun AddBookScreenWithQueryPreview() = ScreenPreview { AddBookScreen(AddBookState(query = "Momo"), onEvent = {}) }

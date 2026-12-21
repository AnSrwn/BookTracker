package com.sauerwein.booktracker.ui.feature.addbook.manual

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.core.book.models.BookField
import com.sauerwein.booktracker.ui.common.languageCodes
import com.sauerwein.booktracker.ui.common.languageName
import com.sauerwein.booktracker.ui.designsystem.component.BodyText
import com.sauerwein.booktracker.ui.designsystem.component.IconSet
import com.sauerwein.booktracker.ui.designsystem.component.InlineButton
import com.sauerwein.booktracker.ui.designsystem.component.InputAction
import com.sauerwein.booktracker.ui.designsystem.component.InputField
import com.sauerwein.booktracker.ui.designsystem.component.InputKeyboard
import com.sauerwein.booktracker.ui.designsystem.component.PickerField
import com.sauerwein.booktracker.ui.designsystem.component.PickerSheet
import com.sauerwein.booktracker.ui.designsystem.component.PrimaryButton
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.ScreenTopBar
import com.sauerwein.booktracker.ui.designsystem.component.TextTone
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import com.sauerwein.booktracker.ui.feature.addbook.resources.Res
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_another_author
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_error_field
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_error_isbn
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_error_pages
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_error_title
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_error_year
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_field_author
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_field_isbn
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_field_language
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_field_pages
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_field_publisher
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_field_title
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_field_year
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_hint_isbn
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_hint_title
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_intro
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_language_not_set
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_language_search
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_save
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_saving
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_title
import com.sauerwein.booktracker.ui.feature.addbook.resources.texts_language
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ManualBookScreen(
    state: ManualBookState,
    onEvent: (ManualBookEvent) -> Unit,
) {
    val textsLanguage = stringResource(Res.string.texts_language)
    val notSet = stringResource(Res.string.manual_book_language_not_set)

    // Save sits below the fields, so an error further up would go unseen
    val fieldViews = remember { BookField.entries.associateWith { BringIntoViewRequester() } }
    LaunchedEffect(state.errors) {
        FORM_ORDER.firstOrNull { it in state.errors }?.let { fieldViews.getValue(it).bringIntoView() }
    }

    ScreenScaffold(
        topBar = { ScreenTopBar(title = stringResource(Res.string.manual_book_title), onBack = { onEvent(ManualBookEvent.BackClicked) }) },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            BodyText(state.introText(), tone = TextTone.MUTED)

            InputField(
                value = state.title,
                onValueChange = { onEvent(ManualBookEvent.TitleChanged(it)) },
                label = stringResource(Res.string.manual_book_field_title),
                error = state.errorFor(BookField.TITLE),
                action = InputAction.NEXT,
                modifier = Modifier.fillMaxWidth().bringIntoViewRequester(fieldViews.getValue(BookField.TITLE)),
            )

            state.authors.forEachIndexed { index, author ->
                InputField(
                    value = author,
                    onValueChange = { onEvent(ManualBookEvent.AuthorChanged(index, it)) },
                    label = stringResource(Res.string.manual_book_field_author),
                    error = if (index == 0) state.errorFor(BookField.AUTHORS) else null,
                    action = InputAction.NEXT,
                    modifier =
                        Modifier.fillMaxWidth().then(
                            if (index ==
                                0
                            ) {
                                Modifier.bringIntoViewRequester(fieldViews.getValue(BookField.AUTHORS))
                            } else {
                                Modifier
                            },
                        ),
                )
            }
            InlineButton(
                text = stringResource(Res.string.manual_book_another_author),
                onClick = { onEvent(ManualBookEvent.AnotherAuthorClicked) },
                icon = IconSet.Add,
            )

            InputField(
                value = state.isbn,
                onValueChange = { onEvent(ManualBookEvent.IsbnChanged(it)) },
                label = stringResource(Res.string.manual_book_field_isbn),
                error = state.errorFor(BookField.ISBN),
                action = InputAction.NEXT,
                modifier = Modifier.fillMaxWidth().bringIntoViewRequester(fieldViews.getValue(BookField.ISBN)),
            )
            InputField(
                value = state.year,
                onValueChange = { onEvent(ManualBookEvent.YearChanged(it)) },
                label = stringResource(Res.string.manual_book_field_year),
                error = state.errorFor(BookField.PUBLICATION_YEAR),
                keyboard = InputKeyboard.NUMBER,
                action = InputAction.NEXT,
                modifier = Modifier.fillMaxWidth().bringIntoViewRequester(fieldViews.getValue(BookField.PUBLICATION_YEAR)),
            )
            InputField(
                value = state.pages,
                onValueChange = { onEvent(ManualBookEvent.PagesChanged(it)) },
                label = stringResource(Res.string.manual_book_field_pages),
                error = state.errorFor(BookField.PAGE_COUNT),
                keyboard = InputKeyboard.NUMBER,
                action = InputAction.NEXT,
                modifier = Modifier.fillMaxWidth().bringIntoViewRequester(fieldViews.getValue(BookField.PAGE_COUNT)),
            )
            InputField(
                value = state.publisher,
                onValueChange = { onEvent(ManualBookEvent.PublisherChanged(it)) },
                label = stringResource(Res.string.manual_book_field_publisher),
                error = state.errorFor(BookField.PUBLISHER),
                modifier = Modifier.fillMaxWidth().bringIntoViewRequester(fieldViews.getValue(BookField.PUBLISHER)),
            )
            PickerField(
                label = stringResource(Res.string.manual_book_field_language),
                value = if (state.language.isEmpty()) notSet else languageName(state.language, textsLanguage),
                onClick = { onEvent(ManualBookEvent.LanguageClicked) },
                modifier = Modifier.fillMaxWidth().bringIntoViewRequester(fieldViews.getValue(BookField.LANGUAGE)),
                error = state.errorFor(BookField.LANGUAGE),
            )

            PrimaryButton(
                text = stringResource(Res.string.manual_book_save),
                onClick = { onEvent(ManualBookEvent.SaveClicked) },
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
                loading = state.saving,
                loadingLabel = stringResource(Res.string.manual_book_saving),
            )
        }
    }

    if (state.isLanguagePickerOpen) {
        val options = remember(textsLanguage, notSet) { languageOptions(languageCodes(), notSet) { languageName(it, textsLanguage) } }

        PickerSheet(
            title = stringResource(Res.string.manual_book_field_language),
            searchPlaceholder = stringResource(Res.string.manual_book_language_search),
            options = options,
            selectedKey = state.language,
            onSelect = { onEvent(ManualBookEvent.LanguageSelected(it)) },
            onDismiss = { onEvent(ManualBookEvent.LanguagePickerDismissed) },
        )
    }
}

private val FORM_ORDER =
    listOf(
        BookField.TITLE,
        BookField.AUTHORS,
        BookField.ISBN,
        BookField.PUBLICATION_YEAR,
        BookField.PAGE_COUNT,
        BookField.PUBLISHER,
        BookField.LANGUAGE,
    )

@Composable
private fun ManualBookState.introText(): String =
    when (prefill) {
        PrefillState.NONE -> stringResource(Res.string.manual_book_intro)
        PrefillState.TITLE -> stringResource(Res.string.manual_book_hint_title)
        PrefillState.ISBN -> stringResource(Res.string.manual_book_hint_isbn)
    }

@Composable
private fun ManualBookState.errorFor(field: BookField): String? {
    if (field !in errors) return null

    return when (field) {
        BookField.TITLE -> stringResource(Res.string.manual_book_error_title)
        BookField.ISBN -> stringResource(Res.string.manual_book_error_isbn)
        BookField.PUBLICATION_YEAR -> stringResource(Res.string.manual_book_error_year)
        BookField.PAGE_COUNT -> stringResource(Res.string.manual_book_error_pages)
        BookField.AUTHORS, BookField.PUBLISHER, BookField.LANGUAGE -> stringResource(Res.string.manual_book_error_field)
    }
}

@ThemePreviews
@Composable
private fun ManualBookScreenEmptyPreview() = ScreenPreview { ManualBookScreen(ManualBookState(), onEvent = {}) }

@ThemePreviews
@Composable
private fun ManualBookScreenFromSearchPreview() =
    ScreenPreview { ManualBookScreen(ManualBookState(title = "Opas Gedichte", prefill = PrefillState.TITLE), onEvent = {}) }

@ThemePreviews
@Composable
private fun ManualBookScreenFromIsbnPreview() =
    ScreenPreview { ManualBookScreen(ManualBookState(isbn = "978-3-16-148410-0", prefill = PrefillState.ISBN), onEvent = {}) }

@ThemePreviews
@Composable
private fun ManualBookScreenTitleMissingPreview() =
    ScreenPreview { ManualBookScreen(ManualBookState(errors = setOf(BookField.TITLE)), onEvent = {}) }

@ThemePreviews
@Composable
private fun ManualBookScreenRejectedLanguagePreview() =
    ScreenPreview {
        ManualBookScreen(ManualBookState(title = "Family recipes", language = "sh", errors = setOf(BookField.LANGUAGE)), onEvent = {})
    }

@ThemePreviews
@Composable
private fun ManualBookScreenSavingPreview() =
    ScreenPreview {
        ManualBookScreen(
            ManualBookState(title = "Family recipes", authors = listOf("Oma", ""), language = "de", saving = true),
            onEvent = {},
        )
    }

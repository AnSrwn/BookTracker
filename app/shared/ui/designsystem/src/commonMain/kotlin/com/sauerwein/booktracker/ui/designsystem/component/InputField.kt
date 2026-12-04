package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

enum class InputKeyboard { TEXT, NUMBER }

enum class InputAction { DONE, NEXT, SEARCH }

/** A labeled text field. The label sits above the field; [error] replaces [hint] and marks the field red. */
@Composable
fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    hint: String? = null,
    error: String? = null,
    keyboard: InputKeyboard = InputKeyboard.TEXT,
    action: InputAction = InputAction.DONE,
    onAction: () -> Unit = {},
    enabled: Boolean = true,
) {
    val colors = BookTrackerTheme.colors
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        // The field itself carries label and error for screen readers, so the visible ones stay silent
        RoleText(
            text = label,
            style = BookTrackerTheme.typography.fieldLabel,
            modifier = Modifier.clearAndSetSemantics {},
            tone = if (error != null) TextTone.ERROR else TextTone.DEFAULT,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier =
                Modifier.fillMaxWidth().heightIn(min = Sizes.fieldHeight).semantics {
                    contentDescription = label
                    if (error != null) error(error)
                },
            enabled = enabled,
            textStyle = BookTrackerTheme.typography.body,
            placeholder = placeholder?.let { { Text(it, style = BookTrackerTheme.typography.body) } },
            isError = error != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard.type(), imeAction = action.ime()),
            // A set callback replaces the default, so Done and Next still hide the keyboard or move the focus
            keyboardActions =
                KeyboardActions(
                    onDone = {
                        onAction()
                        defaultKeyboardAction(ImeAction.Done)
                    },
                    onNext = {
                        onAction()
                        defaultKeyboardAction(ImeAction.Next)
                    },
                    onSearch = { onAction() },
                ),
            shape = BookTrackerTheme.shapes.medium,
            colors = fieldColors(),
        )
        when {
            error != null -> {
                Row(
                    modifier = Modifier.clearAndSetSemantics {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
                ) {
                    IconImage(IconSet.Error, contentDescription = null, tone = IconTone.ERROR, size = IconSize.TINY)
                    RoleText(error, BookTrackerTheme.typography.captionStrong, tone = TextTone.ERROR)
                }
            }

            hint != null -> {
                CaptionText(hint)
            }
        }
    }
}

@Composable
internal fun fieldColors() =
    BookTrackerTheme.colors.let { colors ->
        OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            errorContainerColor = colors.surface,
            disabledContainerColor = colors.surface,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outline,
            errorBorderColor = colors.error,
            cursorColor = colors.primary,
            focusedPlaceholderColor = colors.onSurfaceMuted,
            unfocusedPlaceholderColor = colors.onSurfaceMuted,
            focusedLeadingIconColor = colors.onSurfaceMuted,
            unfocusedLeadingIconColor = colors.onSurfaceMuted,
            focusedTrailingIconColor = colors.onSurface,
            unfocusedTrailingIconColor = colors.onSurface,
        )
    }

private fun InputKeyboard.type() =
    when (this) {
        InputKeyboard.TEXT -> KeyboardType.Text
        InputKeyboard.NUMBER -> KeyboardType.Number
    }

private fun InputAction.ime() =
    when (this) {
        InputAction.DONE -> ImeAction.Done
        InputAction.NEXT -> ImeAction.Next
        InputAction.SEARCH -> ImeAction.Search
    }

@ThemePreviews
@Composable
private fun InputFieldEmptyPreview() = PreviewSurface { InputField("", onValueChange = {}, label = "Publisher", placeholder = "Optional") }

@ThemePreviews
@Composable
private fun InputFieldFilledPreview() =
    PreviewSurface { InputField("Family recipes", onValueChange = {}, label = "Title", hint = "As on the cover") }

@ThemePreviews
@Composable
private fun InputFieldErrorPreview() =
    PreviewSurface {
        InputField("12a", onValueChange = {}, label = "Pages", keyboard = InputKeyboard.NUMBER, error = "Only numbers")
    }

@ThemePreviews
@Composable
private fun InputFieldDisabledPreview() =
    PreviewSurface { InputField("978-3-16-148410-0", onValueChange = {}, label = "ISBN", enabled = false) }

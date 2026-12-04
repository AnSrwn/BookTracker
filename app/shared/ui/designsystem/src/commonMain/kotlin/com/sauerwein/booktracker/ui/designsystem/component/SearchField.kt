package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.resources.Res
import com.sauerwein.booktracker.ui.designsystem.resources.clear_search
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import org.jetbrains.compose.resources.stringResource

/** An extra button at the end of the search field, e.g. "Scan barcode". */
@Immutable
class SearchFieldAction(
    val icon: IconToken,
    val contentDescription: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
)

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    action: SearchFieldAction? = null,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier =
            modifier.fillMaxWidth().heightIn(min = Sizes.fieldHeight).semantics {
                contentDescription = placeholder
            },
        textStyle = BookTrackerTheme.typography.body,
        placeholder = { Text(placeholder, style = BookTrackerTheme.typography.body) },
        leadingIcon = { IconImage(IconSet.Search, contentDescription = null, tone = IconTone.MUTED) },
        trailingIcon = {
            Row {
                if (query.isNotEmpty()) {
                    IconActionButton(IconSet.Clear, stringResource(Res.string.clear_search), onClick = { onQueryChange("") })
                }
                if (action != null) {
                    IconActionButton(action.icon, action.contentDescription, action.onClick, filled = true, enabled = action.enabled)
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        shape = BookTrackerTheme.shapes.full,
        colors = fieldColors(),
    )
}

@ThemePreviews
@Composable
private fun SearchFieldEmptyPreview() =
    PreviewSurface { SearchField("", onQueryChange = {}, onSearch = {}, placeholder = "Title, author or ISBN") }

@ThemePreviews
@Composable
private fun SearchFieldWithQueryPreview() =
    PreviewSurface { SearchField("Momo", onQueryChange = {}, onSearch = {}, placeholder = "Title, author or ISBN") }

@ThemePreviews
@Composable
private fun SearchFieldWithActionPreview() =
    PreviewSurface {
        SearchField(
            query = "",
            onQueryChange = {},
            onSearch = {},
            placeholder = "Title, author or ISBN",
            action = SearchFieldAction(IconSet.Scan, "Scan barcode", onClick = {}),
        )
    }

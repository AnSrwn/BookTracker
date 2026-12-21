package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** One choice in a [PickerSheet]. [key] is what the caller gets back. */
@Immutable
data class PickerOption(
    val key: String,
    val label: String,
)

/**
 * A sheet with a search field above a long list of options, e.g. languages. The options keep their
 * order while the user searches, so the caller decides which ones come first.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSheet(
    title: String,
    searchPlaceholder: String,
    options: List<PickerOption>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = BookTrackerTheme.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = colors.background,
        contentColor = colors.onSurface,
    ) {
        PickerSheetContent(title, searchPlaceholder, options, selectedKey, onSelect)
    }
}

/** Options whose label contains every word of [query], ignoring case. */
internal fun filterPickerOptions(
    options: List<PickerOption>,
    query: String,
): List<PickerOption> {
    val words = query.trim().split(' ').filter { it.isNotEmpty() }
    return options.filter { option -> words.all { option.label.contains(it, ignoreCase = true) } }
}

@Composable
private fun PickerSheetContent(
    title: String,
    searchPlaceholder: String,
    options: List<PickerOption>,
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val shown = remember(options, query) { filterPickerOptions(options, query) }

    Column(
        modifier = Modifier.fillMaxWidth().fillMaxHeight().hideKeyboardOnTapOutside(),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        TitleText(title, modifier = Modifier.padding(horizontal = Spacing.screen))
        SearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = searchPlaceholder,
            modifier = Modifier.padding(horizontal = Spacing.screen),
        )
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(shown, key = { it.key }) { option ->
                PickerOptionRow(option.label, isSelected = option.key == selectedKey, onClick = { onSelect(option.key) })
            }
        }
    }
}

@Composable
private fun PickerOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.touchTarget)
                .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
                .padding(horizontal = Spacing.screen),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        BodyText(label, modifier = Modifier.weight(1f), tone = if (isSelected) TextTone.PRIMARY else TextTone.DEFAULT)
        if (isSelected) IconImage(IconSet.Check, contentDescription = null, tone = IconTone.PRIMARY, size = IconSize.SMALL)
    }
}

private val previewOptions =
    listOf(
        PickerOption("", "Not set"),
        PickerOption("de", "German"),
        PickerOption("en", "English"),
        PickerOption("fr", "French"),
    )

@ThemePreviews
@Composable
private fun PickerSheetContentPreview() =
    PreviewSurface { PickerSheetContent("Language", "Search languages", previewOptions, selectedKey = "de", onSelect = {}) }

@ThemePreviews
@Composable
private fun PickerSheetPreview() =
    PreviewSurface { PickerSheet("Language", "Search languages", previewOptions, selectedKey = "", onSelect = {}, onDismiss = {}) }

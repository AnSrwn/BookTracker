package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** A menu to pick exactly one option. Put it in a `Box` with the button that opens it. */
@Composable
internal fun SelectionMenu(
    expanded: Boolean,
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = BookTrackerTheme.shapes.medium,
        containerColor = BookTrackerTheme.colors.surface,
    ) { SelectionMenuContent(title, options, selectedIndex, onSelect) }
}

@Composable
private fun SelectionMenuContent(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Column(Modifier.widthIn(min = Sizes.menuMinWidth).padding(horizontal = Spacing.xs)) {
        LabelText(title, modifier = Modifier.padding(horizontal = Spacing.s, vertical = Spacing.xs), tone = TextTone.MUTED)

        options.forEachIndexed { index, option ->
            SelectionMenuItem(option, isSelected = index == selectedIndex, onClick = { onSelect(index) })
        }
    }
}

@Composable
private fun SelectionMenuItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = BookTrackerTheme.colors
    val contentColor = if (isSelected) colors.onPrimaryContainer else colors.onSurface

    DropdownMenuItem(
        text = { BodyText(text) },
        onClick = onClick,
        modifier =
            Modifier
                .clip(BookTrackerTheme.shapes.small)
                .background(if (isSelected) colors.primaryContainer else Color.Transparent)
                .semantics {
                    role = Role.RadioButton
                    selected = isSelected
                },
        trailingIcon = if (isSelected) ({ IconImage(IconSet.Check, contentDescription = null, size = IconSize.SMALL) }) else null,
        colors = MenuDefaults.itemColors(textColor = contentColor, trailingIconColor = contentColor),
    )
}

// Shows the content only: a preview does not draw the popup around it
@ThemePreviews
@Composable
private fun SelectionMenuPreview() =
    PreviewSurface { SelectionMenuContent("Sort by", listOf("Recently added", "Title", "Author"), selectedIndex = 0, onSelect = {}) }

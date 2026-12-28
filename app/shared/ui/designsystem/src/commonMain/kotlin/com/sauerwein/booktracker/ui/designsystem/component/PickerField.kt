package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/**
 * A labeled field that shows the chosen option and opens a list on a tap, e.g. a [PickerSheet].
 * It looks like an [InputField], so a form reads as one; [error] marks it red the same way.
 */
@Composable
fun PickerField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    error: String? = null,
) {
    val colors = BookTrackerTheme.colors
    val shape = BookTrackerTheme.shapes.medium

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        // The field carries label and error for screen readers, so the visible ones stay silent
        RoleText(
            text = label,
            style = BookTrackerTheme.typography.fieldLabel,
            modifier = Modifier.clearAndSetSemantics {},
            tone = if (error != null) TextTone.ERROR else TextTone.DEFAULT,
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = Sizes.fieldHeight)
                    .clip(shape)
                    .background(colors.surface)
                    .border(BorderStroke(Sizes.border, if (error != null) colors.error else colors.outline), shape)
                    .clickable(enabled = enabled, onClick = onClick)
                    // Replaces the value text inside, which screen readers would read a second time
                    .clearAndSetSemantics {
                        role = Role.DropdownList
                        contentDescription = "$label, $value"
                        if (error != null) error(error)
                    }.padding(horizontal = Spacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BodyText(value, modifier = Modifier.weight(1f), maxLines = 1)
            IconImage(IconSet.ChevronRight, contentDescription = null, tone = IconTone.MUTED, size = IconSize.SMALL)
        }
        if (error != null) {
            Row(
                modifier = Modifier.clearAndSetSemantics {},
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                IconImage(IconSet.Error, contentDescription = null, tone = IconTone.ERROR, size = IconSize.TINY)
                RoleText(error, BookTrackerTheme.typography.captionStrong, tone = TextTone.ERROR)
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PickerFieldPreview() = PreviewSurface { PickerField(label = "Language", value = "German", onClick = {}) }

@ThemePreviews
@Composable
private fun PickerFieldNotSetPreview() = PreviewSurface { PickerField(label = "Language", value = "Not set", onClick = {}) }

@ThemePreviews
@Composable
private fun PickerFieldErrorPreview() =
    PreviewSurface { PickerField(label = "Language", value = "Serbo-Croatian", onClick = {}, error = "Check this field.") }

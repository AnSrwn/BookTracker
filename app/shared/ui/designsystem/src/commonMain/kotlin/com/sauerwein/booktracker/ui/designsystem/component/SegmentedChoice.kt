package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme

/** One of a few options side by side, e.g. the server on the developer screen. The segments share the width. */
@Composable
fun <T> SegmentedChoice(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = BookTrackerTheme.colors

    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                modifier = Modifier.weight(1f),
                enabled = enabled,
                colors =
                    SegmentedButtonDefaults.colors(
                        activeContainerColor = colors.primaryContainer,
                        activeContentColor = colors.onPrimaryContainer,
                        activeBorderColor = colors.outline,
                        inactiveContainerColor = colors.surface,
                        inactiveContentColor = colors.onSurface,
                        inactiveBorderColor = colors.outline,
                    ),
            ) {
                RoleText(text = label(option), style = BookTrackerTheme.typography.label, maxLines = 1)
            }
        }
    }
}

@ThemePreviews
@Composable
private fun SegmentedChoicePreview() =
    PreviewSurface {
        SegmentedChoice(options = listOf("Development", "Production"), selected = "Development", onSelect = {}, label = { it })
    }

@ThemePreviews
@Composable
private fun SegmentedChoiceThreeOptionsPreview() =
    PreviewSurface {
        SegmentedChoice(options = listOf("Want to read", "Reading", "Read"), selected = "Reading", onSelect = {}, label = { it })
    }

@ThemePreviews
@Composable
private fun SegmentedChoiceDisabledPreview() =
    PreviewSurface {
        SegmentedChoice(
            options = listOf("Development", "Production"),
            selected = "Development",
            onSelect = {},
            label = { it },
            enabled = false,
        )
    }

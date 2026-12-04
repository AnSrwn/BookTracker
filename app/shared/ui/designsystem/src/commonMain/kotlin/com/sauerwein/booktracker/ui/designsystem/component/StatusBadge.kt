package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** A small pill that marks a state, e.g. "Private". */
@Composable
fun StatusBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = BookTrackerTheme.colors
    RoleText(
        text = text,
        style = BookTrackerTheme.typography.tab.copy(color = colors.tertiary),
        modifier =
            modifier
                .background(colors.tertiaryContainer, BookTrackerTheme.shapes.full)
                .padding(horizontal = Spacing.xs, vertical = Spacing.xxs),
        maxLines = 1,
    )
}

@ThemePreviews
@Composable
private fun StatusBadgePreview() = PreviewSurface { StatusBadge("Private") }

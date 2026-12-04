package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** A surface that groups related content on the screen background. */
@Composable
fun ContentCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = BookTrackerTheme.colors
    val cardColors = CardDefaults.cardColors(containerColor = colors.surface, contentColor = colors.onSurface)
    val border = BorderStroke(Sizes.border, colors.divider)
    val shape = BookTrackerTheme.shapes.large
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, colors = cardColors, border = border, content = content)
    } else {
        Card(modifier = modifier, shape = shape, colors = cardColors, border = border, content = content)
    }
}

@ThemePreviews
@Composable
private fun ContentCardPreview() =
    PreviewSurface {
        ContentCard { BodyText("A card with content", modifier = Modifier.padding(Spacing.m)) }
        ContentCard(onClick = {}) { BodyText("A card you can tap", modifier = Modifier.padding(Spacing.m)) }
    }

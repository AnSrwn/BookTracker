package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes

/** Hidden from screen readers: the name next to it already says who it is. */
@Composable
fun InitialsAvatar(
    initials: String,
    modifier: Modifier = Modifier,
) {
    val colors = BookTrackerTheme.colors

    Box(
        modifier =
            modifier
                .size(Sizes.avatar)
                .background(colors.primaryContainer, CircleShape)
                .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = BookTrackerTheme.typography.headlineSmall,
            color = colors.onPrimaryContainer,
            maxLines = 1,
        )
    }
}

@ThemePreviews
@Composable
private fun InitialsAvatarPreview() = PreviewSurface { InitialsAvatar("JR") }

@ThemePreviews
@Composable
private fun InitialsAvatarSingleLetterPreview() = PreviewSurface { InitialsAvatar("J") }

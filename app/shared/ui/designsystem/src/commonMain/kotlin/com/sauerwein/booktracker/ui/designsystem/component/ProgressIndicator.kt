package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.resources.Res
import com.sauerwein.booktracker.ui.designsystem.resources.loading
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import org.jetbrains.compose.resources.stringResource

enum class ProgressSize(
    internal val dp: Dp,
) {
    INLINE(Sizes.progressInline),
    SCREEN(Sizes.progressScreen),
}

@Composable
fun ProgressIndicator(
    modifier: Modifier = Modifier,
    size: ProgressSize = ProgressSize.SCREEN,
) = ProgressIndicator(modifier, size.dp, BookTrackerTheme.colors.primary)

// The only use of Material's experimental Expressive API; swapping the indicator happens here
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ProgressIndicator(
    modifier: Modifier,
    size: Dp,
    color: Color,
    describe: Boolean = true,
) {
    val description = stringResource(Res.string.loading)
    // Inside a button the button itself says it is busy, so the indicator stays silent there
    val semantics = if (describe) Modifier.semantics { contentDescription = description } else Modifier.clearAndSetSemantics {}
    LoadingIndicator(
        modifier = modifier.size(size).then(semantics),
        color = color,
    )
}

@ThemePreviews
@Composable
private fun ProgressIndicatorScreenPreview() = PreviewSurface { ProgressIndicator() }

@ThemePreviews
@Composable
private fun ProgressIndicatorInlinePreview() = PreviewSurface { ProgressIndicator(size = ProgressSize.INLINE) }

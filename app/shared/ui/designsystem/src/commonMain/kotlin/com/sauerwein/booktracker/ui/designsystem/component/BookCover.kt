package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes

enum class CoverSize(
    internal val dp: DpSize,
    internal val icon: Dp,
) {
    ROW(DpSize(Sizes.coverRowWidth, Sizes.coverRowHeight), Sizes.icon),
    DETAIL(DpSize(Sizes.coverDetailWidth, Sizes.coverDetailHeight), Sizes.buttonSmall),
}

/** The title stands next to every cover, so the picture is hidden from screen readers. */
@Composable
fun BookCover(
    url: String?,
    modifier: Modifier = Modifier,
    size: CoverSize = CoverSize.ROW,
) {
    val colors = BookTrackerTheme.colors
    val shape =
        when (size) {
            CoverSize.ROW -> BookTrackerTheme.shapes.small
            CoverSize.DETAIL -> BookTrackerTheme.shapes.medium
        }

    Box(
        modifier =
            modifier
                .size(size.dp)
                .clip(shape)
                .background(colors.coverPlaceholder)
                .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        // Lies below the picture, so it shows while that loads, when it fails and when there is none
        Icon(
            painter = iconPainter(IconSet.OpenBook, size.icon),
            contentDescription = null,
            modifier = Modifier.size(size.icon),
            tint = colors.onCoverPlaceholder,
        )

        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun BookCoverPlaceholderPreview() =
    PreviewSurface {
        Row { CoverSize.entries.forEach { BookCover(url = null, size = it) } }
    }

@OptIn(ExperimentalCoilApi::class)
@ThemePreviews
@Composable
private fun BookCoverLoadedPreview() =
    PreviewSurface {
        val cover = BookTrackerTheme.colors.tertiary.toArgb()

        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides AsyncImagePreviewHandler { ColorImage(cover) }) {
            Row { CoverSize.entries.forEach { BookCover(url = "https://covers.example/1.jpg", size = it) } }
        }
    }

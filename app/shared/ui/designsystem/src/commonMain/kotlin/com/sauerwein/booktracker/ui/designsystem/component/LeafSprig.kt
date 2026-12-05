package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes

enum class LeafSprigSize(
    internal val dp: Dp,
) {
    SMALL(Sizes.leafSprigSmall),
    LARGE(Sizes.leafSprigLarge),
}

/** Decoration only, so hidden from screen readers. */
@Composable
fun LeafSprig(
    modifier: Modifier = Modifier,
    size: LeafSprigSize = LeafSprigSize.SMALL,
    rotation: Float = 0f,
    mirrored: Boolean = false,
) {
    val color = BookTrackerTheme.colors.leaf

    Canvas(
        modifier
            .size(size.dp)
            .rotate(rotation)
            .scale(scaleX = if (mirrored) -1f else 1f, scaleY = 1f)
            .clearAndSetSemantics {},
    ) {
        // The path is drawn in a 130 x 130 box, the same as the mockup's SVG
        scale(this.size.minDimension / VIEW_BOX, pivot = Offset.Zero) {
            drawPath(SprigPath, color, style = OUTLINE)
        }
    }
}

private const val VIEW_BOX = 130f
private val OUTLINE = Stroke(width = 1.6f, cap = StrokeCap.Round)

private val SprigPath =
    PathParser()
        .parsePathString(
            "M118 6 C96 30 84 56 78 92 C76 104 72 116 64 126 " +
                "M104 26 C112 22 120 24 124 30 C116 34 108 32 104 26 Z " +
                "M100 34 C90 26 80 26 74 32 C82 40 92 40 100 34 Z " +
                "M92 52 C100 46 110 48 114 56 C106 60 96 58 92 52 Z " +
                "M88 60 C78 54 68 56 64 62 C72 70 82 68 88 60 Z " +
                "M82 82 C90 76 100 78 104 86 C96 90 86 88 82 82 Z",
        ).toPath()

@ThemePreviews
@Composable
private fun LeafSprigPreview() = PreviewSurface { LeafSprig() }

@ThemePreviews
@Composable
private fun LeafSprigLargeTurnedPreview() = PreviewSurface { LeafSprig(size = LeafSprigSize.LARGE, rotation = 160f, mirrored = true) }

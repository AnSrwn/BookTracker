package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class IllustrationSize(
    internal val dp: Dp,
) {
    SMALL(Sizes.illustrationSmall),
    LARGE(Sizes.illustrationLarge),
}

/** The open book with a leaf sprig on a cookie shape, for empty and error states. Decorative only. */
@Composable
fun SpotIllustration(
    modifier: Modifier = Modifier,
    size: IllustrationSize = IllustrationSize.SMALL,
) {
    val colors = BookTrackerTheme.colors
    Canvas(modifier.size(size.dp).clearAndSetSemantics {}) {
        // The paths are drawn in a 100 x 100 box, the same as the mockup's SVG
        scale(this.size.minDimension / VIEW_BOX, pivot = Offset.Zero) {
            drawPath(CookiePath, colors.primaryContainer)
            drawPath(BookPath, colors.illustrationPage)
            drawPath(BookPath, colors.onPrimaryContainer, style = OUTLINE)
            drawPath(BookLinesPath, colors.onPrimaryContainer, style = OUTLINE)
            drawPath(StemPath, colors.illustrationLeafOutline, style = OUTLINE)
            LeafPaths.forEach { leaf ->
                drawPath(leaf, colors.illustrationLeaf)
                drawPath(leaf, colors.illustrationLeafOutline, style = OUTLINE)
            }
        }
    }
}

private const val VIEW_BOX = 100f
private val OUTLINE = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)

// Nine soft bumps around the center, like Material's 9-sided cookie
private val CookiePath =
    Path().apply {
        val steps = 180
        for (i in 0..steps) {
            val angle = 2 * PI * i / steps
            val radius = 45 + 3.2 * cos(9 * angle)
            val x = (50 + radius * cos(angle)).toFloat()
            val y = (50 + radius * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

private fun path(data: String) = PathParser().parsePathString(data).toPath()

private val StemPath = path("M50 64 C50 52 52 41 57 29")
private val LeafPaths =
    listOf(
        path("M50.5 53 C42 51 37.5 44 39 37 C46.5 38.5 51 44.5 50.5 53 Z"),
        path("M52.5 44 C60 41.5 65.5 35 65.5 28.5 C58.5 29.5 53.5 35.5 52.5 44 Z"),
        path("M57 29.5 C56 23.5 58.5 19 63 17 C64 23 61.5 27.5 57 29.5 Z"),
    )
private val BookPath = path("M21 63 Q35.5 56 50 64 Q64.5 56 79 63 L79 81 Q64.5 75 50 83 Q35.5 75 21 81 Z")
private val BookLinesPath =
    path("M50 64 L50 83 M27 66.5 Q35 63.5 44 67 M27 71.5 Q35 68.5 44 72 M56 67 Q65 63.5 73 66.5 M56 72 Q65 68.5 73 71.5")

@ThemePreviews
@Composable
private fun SpotIllustrationSmallPreview() = PreviewSurface { SpotIllustration() }

@ThemePreviews
@Composable
private fun SpotIllustrationLargePreview() = PreviewSurface { SpotIllustration(size = IllustrationSize.LARGE) }

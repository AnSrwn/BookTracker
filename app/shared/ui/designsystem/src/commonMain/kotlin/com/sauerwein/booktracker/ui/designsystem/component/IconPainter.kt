package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import kotlin.math.min

/** Android draws the icon's drawable; iOS its SF Symbol, so each platform keeps its own icon style. */
@Composable
internal expect fun iconPainter(
    icon: IconToken,
    size: Dp,
): Painter

// Material icons leave 2 of 24 units free on each side; symbols get the same room
private const val GLYPH_SHARE = 20.0 / 24.0

internal data class SymbolRect(
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
)

/** Fits a symbol of the given size into a square icon box, centered and with the Material inset. */
internal fun symbolRect(
    box: Double,
    symbolWidth: Double,
    symbolHeight: Double,
): SymbolRect {
    val area = box * GLYPH_SHARE
    val scale = min(area / symbolWidth, area / symbolHeight)
    val width = symbolWidth * scale
    val height = symbolHeight * scale
    return SymbolRect((box - width) / 2, (box - height) / 2, width, height)
}

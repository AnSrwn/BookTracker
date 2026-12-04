package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.skia.Image
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.UIKit.UIColor
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.UIImageRenderingMode
import platform.UIKit.UIImageSymbolConfiguration
import platform.UIKit.UIImageSymbolWeightMedium
import platform.posix.memcpy

// Drawn once per symbol and pixel size for the whole app, so a list with an icon per row draws it
// only once. Composition runs on the main thread, so a plain map is enough. Icon tints the black
// bitmap like a drawable.
private val symbolCache = mutableMapOf<Pair<String, Int>, ImageBitmap?>()

@Composable
internal actual fun iconPainter(
    icon: IconToken,
    size: Dp,
): Painter {
    val px = with(LocalDensity.current) { size.roundToPx() }
    val key = icon.symbol to px
    // getOrPut would draw an unknown symbol again each time, because its cached value is null
    val bitmap = if (key in symbolCache) symbolCache[key] else renderSymbol(icon.symbol, px.toDouble()).also { symbolCache[key] = it }
    // An unknown symbol falls back to the drawable, so an icon never goes missing
    return if (bitmap != null) remember(bitmap) { BitmapPainter(bitmap) } else painterResource(icon.resource)
}

@OptIn(ExperimentalForeignApi::class)
private fun renderSymbol(
    name: String,
    box: Double,
): ImageBitmap? {
    val configuration = UIImageSymbolConfiguration.configurationWithPointSize(box, UIImageSymbolWeightMedium)
    val symbol =
        UIImage
            .systemImageNamed(name, withConfiguration = configuration)
            ?.imageWithTintColor(UIColor.blackColor, UIImageRenderingMode.UIImageRenderingModeAlwaysOriginal)
            ?: return null
    val rect = symbol.size.useContents { symbolRect(box, width, height) }
    // Scale 1: the box is already in pixels
    val format = UIGraphicsImageRendererFormat.preferredFormat().apply { setScale(1.0) }
    val image =
        UIGraphicsImageRenderer(CGSizeMake(box, box), format).imageWithActions {
            symbol.drawInRect(CGRectMake(rect.x, rect.y, rect.width, rect.height))
        }
    val png = UIImagePNGRepresentation(image) ?: return null
    val bytes = ByteArray(png.length.toInt())
    bytes.usePinned { memcpy(it.addressOf(0), png.bytes, png.length) }
    return Image.makeFromEncoded(bytes).toComposeImageBitmap()
}

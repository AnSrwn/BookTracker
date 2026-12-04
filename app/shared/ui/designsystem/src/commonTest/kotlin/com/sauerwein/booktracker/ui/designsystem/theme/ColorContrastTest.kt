package com.sauerwein.booktracker.ui.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertTrue

/** WCAG 2.2 AA: 4.5:1 for text, 3:1 for borders and icons. */
class ColorContrastTest {
    @Test
    fun textMeetsAaInLightMode() = assertPairs(LightColors.textPairs(), TEXT)

    @Test
    fun textMeetsAaInDarkMode() = assertPairs(DarkColors.textPairs(), TEXT)

    @Test
    fun bordersAndIconsMeetAaInLightMode() = assertPairs(LightColors.nonTextPairs(), NON_TEXT)

    @Test
    fun bordersAndIconsMeetAaInDarkMode() = assertPairs(DarkColors.nonTextPairs(), NON_TEXT)

    private fun BookTrackerColors.textPairs() =
        mapOf(
            "onSurface on surface" to (onSurface to surface),
            "onSurface on background" to (onSurface to background),
            "onSurfaceMuted on surface" to (onSurfaceMuted to surface),
            "onSurfaceMuted on background" to (onSurfaceMuted to background),
            "primary on surface" to (primary to surface),
            "primary on background" to (primary to background),
            "onPrimary on primary" to (onPrimary to primary),
            "onPrimaryContainer on primaryContainer" to (onPrimaryContainer to primaryContainer),
            "tertiary on tertiaryContainer" to (tertiary to tertiaryContainer),
            "error on surface" to (error to surface),
            "error on background" to (error to background),
            "onError on error" to (onError to error),
            "onErrorContainer on errorContainer" to (onErrorContainer to errorContainer),
            "onInverseSurface on inverseSurface" to (onInverseSurface to inverseSurface),
            "inversePrimary on inverseSurface" to (inversePrimary to inverseSurface),
        )

    private fun BookTrackerColors.nonTextPairs() =
        mapOf(
            "outline on surface" to (outline to surface),
            "outline on background" to (outline to background),
            // Only the book icon of a missing cover uses it, never text
            "onCoverPlaceholder on coverPlaceholder" to (onCoverPlaceholder to coverPlaceholder),
        )

    private fun assertPairs(
        pairs: Map<String, Pair<Color, Color>>,
        minimum: Double,
    ) {
        val failing =
            pairs
                .mapValues { (_, colors) -> contrast(colors.first, colors.second) }
                .filterValues { it < minimum }
        assertTrue(failing.isEmpty(), "Below $minimum:1: $failing")
    }

    private fun contrast(
        a: Color,
        b: Color,
    ): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private companion object {
        const val TEXT = 4.5
        const val NON_TEXT = 3.0
    }
}

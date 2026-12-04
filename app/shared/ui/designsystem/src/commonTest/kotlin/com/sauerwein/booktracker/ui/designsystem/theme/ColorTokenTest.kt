package com.sauerwein.booktracker.ui.designsystem.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

/** The color roles of the "Design system" board, light and dark. */
class ColorTokenTest {
    @Test
    fun lightColorsMatchTheBoard() {
        assertEquals(
            mapOf(
                "background" to 0xFFF6EEE3,
                "surface" to 0xFFFFFAF4,
                "onSurface" to 0xFF1F2940,
                "onSurfaceMuted" to 0xFF625E6B,
                "primary" to 0xFFAA531B,
                "onPrimary" to 0xFFFFFFFF,
                "primaryContainer" to 0xFFF4D88E,
                "onPrimaryContainer" to 0xFF8A410F,
                "tertiary" to 0xFF4A55B8,
                "tertiaryContainer" to 0xFFE2E4F8,
                "outline" to 0xFF8F8473,
                "divider" to 0xFFEADFD1,
                "error" to 0xFFB3261E,
                "onError" to 0xFFFFFFFF,
                "errorContainer" to 0xFFF9DEDC,
                "onErrorContainer" to 0xFF8C1D18,
                "inverseSurface" to 0xFF1F2940,
                "onInverseSurface" to 0xFFF6EEE3,
                "inversePrimary" to 0xFFF2A66A,
                "coverPlaceholder" to 0xFFE3A33B,
                "onCoverPlaceholder" to 0xFF8A410F,
                "leaf" to 0xFF9DAF8E,
                "illustrationLeaf" to 0xFF9DAF8E,
                "illustrationLeafOutline" to 0xFF5F7356,
                "illustrationPage" to 0xFFFFFAF4,
                "scrim" to 0x730A0C14,
            ).mapValues { Color(it.value) },
            LightColors.roles(),
        )
    }

    @Test
    fun darkColorsMatchTheBoard() {
        assertEquals(
            mapOf(
                "background" to 0xFF161B29,
                "surface" to 0xFF20273A,
                "onSurface" to 0xFFF4ECE3,
                "onSurfaceMuted" to 0xFFA9AEC2,
                "primary" to 0xFFF2A66A,
                "onPrimary" to 0xFF3A1D08,
                "primaryContainer" to 0xFFE9B54F,
                "onPrimaryContainer" to 0xFF2A1A08,
                "tertiary" to 0xFFA9B0F2,
                "tertiaryContainer" to 0xFF2C3358,
                "outline" to 0xFF6A7593,
                "divider" to 0xFF2E3650,
                "error" to 0xFFF2B8B5,
                "onError" to 0xFF601410,
                "errorContainer" to 0xFF8C1D18,
                "onErrorContainer" to 0xFFF9DEDC,
                "inverseSurface" to 0xFFF4ECE3,
                "onInverseSurface" to 0xFF1F2940,
                "inversePrimary" to 0xFF8A410F,
                "coverPlaceholder" to 0xFFC98F2E,
                "onCoverPlaceholder" to 0xFF2A1A08,
                "leaf" to 0xFF4A5A44,
                "illustrationLeaf" to 0xFF9DAF8E,
                "illustrationLeafOutline" to 0xFF5F7356,
                "illustrationPage" to 0xFFFFFAF4,
                "scrim" to 0x730A0C14,
            ).mapValues { Color(it.value) },
            DarkColors.roles(),
        )
    }

    private fun BookTrackerColors.roles() =
        mapOf(
            "background" to background,
            "surface" to surface,
            "onSurface" to onSurface,
            "onSurfaceMuted" to onSurfaceMuted,
            "primary" to primary,
            "onPrimary" to onPrimary,
            "primaryContainer" to primaryContainer,
            "onPrimaryContainer" to onPrimaryContainer,
            "tertiary" to tertiary,
            "tertiaryContainer" to tertiaryContainer,
            "outline" to outline,
            "divider" to divider,
            "error" to error,
            "onError" to onError,
            "errorContainer" to errorContainer,
            "onErrorContainer" to onErrorContainer,
            "inverseSurface" to inverseSurface,
            "onInverseSurface" to onInverseSurface,
            "inversePrimary" to inversePrimary,
            "coverPlaceholder" to coverPlaceholder,
            "onCoverPlaceholder" to onCoverPlaceholder,
            "leaf" to leaf,
            "illustrationLeaf" to illustrationLeaf,
            "illustrationLeafOutline" to illustrationLeafOutline,
            "illustrationPage" to illustrationPage,
            "scrim" to scrim,
        )
}

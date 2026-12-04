package com.sauerwein.booktracker.ui.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val LocalColors = staticCompositionLocalOf { LightColors }
private val LocalTypography = staticCompositionLocalOf<BookTrackerTypography> { error("BookTrackerTheme is missing") }
private val LocalShapes = staticCompositionLocalOf { BookTrackerShapes() }
private val LocalDark = staticCompositionLocalOf { false }

@Composable
fun BookTrackerTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark =
        when (mode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    val colors = if (dark) DarkColors else LightColors
    val typography = rememberBookTrackerTypography()
    val shapes = BookTrackerShapes()
    CompositionLocalProvider(
        LocalColors provides colors,
        LocalTypography provides typography,
        LocalShapes provides shapes,
        LocalDark provides dark,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colors.toMaterial(dark),
            motionScheme = MotionScheme.expressive(),
            shapes = shapes.toMaterial(),
            typography = typography.toMaterial(),
        ) {
            // Text and icons without their own color use it; outside a Scaffold, for example in previews, it would be black
            CompositionLocalProvider(LocalContentColor provides colors.onSurface, content = content)
        }
    }
}

// Only the design system reads the tokens; screens get them through its components (ADR-008)
internal object BookTrackerTheme {
    val colors: BookTrackerColors
        @Composable @ReadOnlyComposable
        get() = LocalColors.current

    val typography: BookTrackerTypography
        @Composable @ReadOnlyComposable
        get() = LocalTypography.current

    val shapes: BookTrackerShapes
        @Composable @ReadOnlyComposable
        get() = LocalShapes.current

    /** Native iOS views follow the app's theme choice, not only the system's. */
    val isDark: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalDark.current
}

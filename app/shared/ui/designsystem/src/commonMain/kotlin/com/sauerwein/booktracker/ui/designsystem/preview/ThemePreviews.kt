package com.sauerwein.booktracker.ui.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** Shows a preview in light and dark. Put it on every preview function of a component or screen. */
@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT)
annotation class ThemePreviews

// Android's Configuration.UI_MODE_NIGHT_YES | UI_MODE_TYPE_NORMAL; common code cannot reach the constant
private const val UI_MODE_NIGHT = 0x21

/** Theme and screen background for a component preview, with the parts stacked. */
@Composable
fun PreviewSurface(content: @Composable ColumnScope.() -> Unit) {
    BookTrackerTheme {
        Column(
            modifier = Modifier.background(BookTrackerTheme.colors.background).padding(Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
            content = content,
        )
    }
}

/** Theme for a whole-screen preview; the screen's scaffold draws the background. */
@Composable
fun ScreenPreview(content: @Composable () -> Unit) {
    BookTrackerTheme(content = content)
}

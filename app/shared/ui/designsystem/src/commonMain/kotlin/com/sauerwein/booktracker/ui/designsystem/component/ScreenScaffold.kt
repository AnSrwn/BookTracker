package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

@Composable
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    messageHost: @Composable () -> Unit = {},
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        // Every screen with an input field gets this, so no screen can forget it
        modifier = modifier.hideKeyboardOnTapOutside(),
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = messageHost,
        containerColor = BookTrackerTheme.colors.background,
        contentColor = BookTrackerTheme.colors.onSurface,
        contentWindowInsets = contentWindowInsets,
        content = content,
    )
}

@ThemePreviews
@Composable
private fun ScreenScaffoldPreview() =
    ScreenPreview {
        ScreenScaffold(
            topBar = { ScreenTopBar(title = "Account") },
            messageHost = { MessageBar("Book added") },
        ) { padding -> BodyText("Content", modifier = Modifier.padding(padding).padding(Spacing.screen)) }
    }

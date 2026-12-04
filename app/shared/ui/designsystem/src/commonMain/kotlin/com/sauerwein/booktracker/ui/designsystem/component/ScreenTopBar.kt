package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.resources.Res
import com.sauerwein.booktracker.ui.designsystem.resources.back
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = BookTrackerTheme.colors
    TopAppBar(
        // Tab roots get the big headline of the mockups; pushed screens with a back button the smaller title
        title = {
            val style = if (onBack == null) BookTrackerTheme.typography.headline else BookTrackerTheme.typography.title
            RoleText(title, style, maxLines = 1)
        },
        modifier = modifier,
        navigationIcon = {
            if (onBack != null) IconActionButton(IconSet.Back, stringResource(Res.string.back), onBack)
        },
        actions = actions,
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
                titleContentColor = colors.onSurface,
                navigationIconContentColor = colors.onSurface,
                actionIconContentColor = colors.onSurface,
            ),
    )
}

@ThemePreviews
@Composable
private fun ScreenTopBarRootPreview() = PreviewSurface { ScreenTopBar(title = "My books") }

@ThemePreviews
@Composable
private fun ScreenTopBarWithBackPreview() = PreviewSurface { ScreenTopBar(title = "Add by hand", onBack = {}) }

@ThemePreviews
@Composable
private fun ScreenTopBarWithActionPreview() =
    PreviewSurface {
        ScreenTopBar(title = "Der Steppenwolf", onBack = {}, actions = { IconActionButton(IconSet.Check, "Save", onClick = {}) })
    }

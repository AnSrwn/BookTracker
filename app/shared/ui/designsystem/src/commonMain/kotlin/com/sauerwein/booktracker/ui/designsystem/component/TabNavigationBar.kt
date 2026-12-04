package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme

/** The Android tab bar. iOS uses its native tab bar instead. */
@Composable
fun TabNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    // The line on top separates the bar from content of the same color, as in the mockup
    Column(modifier) {
        ListDivider()
        NavigationBar(containerColor = BookTrackerTheme.colors.surface, content = content)
    }
}

@Composable
fun RowScope.TabNavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: IconToken,
    selectedIcon: IconToken,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = BookTrackerTheme.colors
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { IconImage(if (selected) selectedIcon else icon, contentDescription = null) },
        modifier = modifier,
        label = {
            val style = if (selected) BookTrackerTheme.typography.tabSelected else BookTrackerTheme.typography.tab
            RoleText(label, style, maxLines = 1)
        },
        colors =
            NavigationBarItemDefaults.colors(
                selectedIconColor = colors.onPrimaryContainer,
                selectedTextColor = colors.primary,
                indicatorColor = colors.primaryContainer,
                unselectedIconColor = colors.onSurfaceMuted,
                unselectedTextColor = colors.onSurfaceMuted,
            ),
    )
}

@ThemePreviews
@Composable
private fun TabNavigationBarFirstSelectedPreview() =
    PreviewSurface {
        TabNavigationBar {
            TabNavigationItem(true, onClick = {}, IconSet.Bookshelf, IconSet.BookshelfSelected, "Bookshelf")
            TabNavigationItem(false, onClick = {}, IconSet.AddBook, IconSet.AddBookSelected, "Add book")
            TabNavigationItem(false, onClick = {}, IconSet.Account, IconSet.AccountSelected, "Account")
        }
    }

@ThemePreviews
@Composable
private fun TabNavigationBarLastSelectedPreview() =
    PreviewSurface {
        TabNavigationBar {
            TabNavigationItem(false, onClick = {}, IconSet.Bookshelf, IconSet.BookshelfSelected, "Bookshelf")
            TabNavigationItem(false, onClick = {}, IconSet.AddBook, IconSet.AddBookSelected, "Add book")
            TabNavigationItem(true, onClick = {}, IconSet.Account, IconSet.AccountSelected, "Account")
        }
    }

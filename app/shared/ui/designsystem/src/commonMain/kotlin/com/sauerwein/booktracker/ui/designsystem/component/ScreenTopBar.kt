package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.resources.Res
import com.sauerwein.booktracker.ui.designsystem.resources.back
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/** An icon action on the right of [ScreenTopBar]. While [loading], taps do nothing. */
class TopBarAction(
    val icon: IconToken,
    val label: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val loading: Boolean = false,
)

/** A button on the right of [ScreenTopBar] that opens a menu with one selected option, e.g. to sort. */
class TopBarMenu(
    val icon: IconToken,
    val label: String,
    val title: String,
    val options: List<String>,
    val selectedIndex: Int,
    val onSelect: (Int) -> Unit,
)

// Actions are data, not a composable slot, so every bar button is a BarButton (glass on iOS 26+)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: List<TopBarAction> = emptyList(),
    menu: TopBarMenu? = null,
) {
    val colors = BookTrackerTheme.colors

    TopAppBar(
        // Tab roots get the big headline of the mockups; pushed screens with a back button the smaller title
        title = {
            val style = if (onBack == null) BookTrackerTheme.typography.headline else BookTrackerTheme.typography.title
            Column {
                RoleText(title, style, maxLines = 1)
                if (subtitle != null) CaptionText(subtitle, maxLines = 1)
            }
        },
        modifier = modifier,
        expandedHeight = if (subtitle == null) TopAppBarDefaults.TopAppBarExpandedHeight else twoLineHeight(),
        navigationIcon = {
            if (onBack != null) BarButton(IconSet.Back, stringResource(Res.string.back), onBack, enabled = true, loading = false)
        },
        actions = {
            actions.forEach { BarButton(it.icon, it.label, it.onClick, it.enabled, it.loading) }
            if (menu != null) MenuButton(menu)
        },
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

// The bar does not grow with its content, and large system fonts need more than its default height
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun twoLineHeight(): Dp {
    val typography = BookTrackerTheme.typography
    val textHeight = with(LocalDensity.current) { typography.headline.lineHeight.toDp() + typography.caption.lineHeight.toDp() }

    return maxOf(textHeight + Spacing.xs, TopAppBarDefaults.TopAppBarExpandedHeight)
}

@Composable
private fun MenuButton(menu: TopBarMenu) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Box {
        BarButton(menu.icon, menu.label, onClick = { expanded = true }, enabled = true, loading = false)
        SelectionMenu(
            expanded = expanded,
            title = menu.title,
            options = menu.options,
            selectedIndex = menu.selectedIndex,
            onSelect = { index ->
                expanded = false
                menu.onSelect(index)
            },
            onDismiss = { expanded = false },
        )
    }
}

@ThemePreviews
@Composable
private fun ScreenTopBarRootPreview() = PreviewSurface { ScreenTopBar(title = "My books") }

@ThemePreviews
@Composable
private fun ScreenTopBarWithSubtitleAndMenuPreview() =
    PreviewSurface {
        ScreenTopBar(
            title = "My books",
            subtitle = "5 books · Recently added",
            menu = TopBarMenu(IconSet.Sort, "Sort", "Sort by", listOf("Recently added", "Title"), selectedIndex = 0, onSelect = {}),
        )
    }

@ThemePreviews
@Composable
private fun ScreenTopBarWithBackPreview() = PreviewSurface { ScreenTopBar(title = "Add by hand", onBack = {}) }

@ThemePreviews
@Composable
private fun ScreenTopBarWithActionPreview() =
    PreviewSurface {
        ScreenTopBar(title = "Der Steppenwolf", onBack = {}, actions = listOf(TopBarAction(IconSet.Check, "Save", onClick = {})))
    }

@ThemePreviews
@Composable
private fun ScreenTopBarWithLoadingActionPreview() =
    PreviewSurface {
        ScreenTopBar(
            title = "Der Steppenwolf",
            onBack = {},
            actions = listOf(TopBarAction(IconSet.Check, "Save", onClick = {}, loading = true)),
        )
    }

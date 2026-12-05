package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** Rows in one card, e.g. the account settings. Put a [ListDivider] between rows. */
@Composable
fun ListGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) = ContentCard(modifier = modifier, content = content)

@Composable
fun ListDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = Sizes.border, color = BookTrackerTheme.colors.divider)
}

enum class ListRowTone {
    DEFAULT,

    /** An action such as "Sign out": in the primary color, without a chevron. */
    PRIMARY,
    DESTRUCTIVE,
}

/** One row: title, optional supporting text and value. A row with [onClick] shows a chevron. */
@Composable
fun ListRow(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    value: String? = null,
    icon: IconToken? = null,
    tone: ListRowTone = ListRowTone.DEFAULT,
    onClick: (() -> Unit)? = null,
) {
    val colors = BookTrackerTheme.colors
    val textTone =
        when (tone) {
            ListRowTone.DEFAULT -> TextTone.DEFAULT
            ListRowTone.PRIMARY -> TextTone.PRIMARY
            ListRowTone.DESTRUCTIVE -> TextTone.ERROR
        }
    val iconTone =
        when (tone) {
            ListRowTone.DEFAULT -> IconTone.MUTED
            ListRowTone.PRIMARY -> IconTone.PRIMARY
            ListRowTone.DESTRUCTIVE -> IconTone.ERROR
        }
    val headline: @Composable () -> Unit = { BodyText(title, tone = textTone) }
    val supporting: (@Composable () -> Unit)? = supportingText?.let { { CaptionText(it) } }
    val leading: (@Composable () -> Unit)? = icon?.let { { IconImage(it, contentDescription = null, tone = iconTone) } }
    val trailing: (@Composable () -> Unit)? =
        if (value != null || onClick != null) {
            {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    if (value != null) CaptionText(value)
                    if (onClick != null && tone == ListRowTone.DEFAULT) {
                        IconImage(IconSet.ChevronRight, contentDescription = null, tone = IconTone.MUTED)
                    }
                }
            }
        } else {
            null
        }
    val itemColors = ListItemDefaults.colors(containerColor = colors.surface)
    if (onClick != null) {
        ListItem(
            onClick = onClick,
            modifier = modifier,
            leadingContent = leading,
            trailingContent = trailing,
            supportingContent = supporting,
            colors = itemColors,
            content = headline,
        )
    } else {
        ListItem(
            modifier = modifier,
            leadingContent = leading,
            trailingContent = trailing,
            supportingContent = supporting,
            colors = itemColors,
            content = headline,
        )
    }
}

@ThemePreviews
@Composable
private fun ListGroupPreview() =
    PreviewSurface {
        ListGroup {
            ListRow("Theme", value = "System", onClick = {})
            ListDivider()
            ListRow("About BookTracker", supportingText = "Version 1.0", onClick = {})
            ListDivider()
            ListRow("Languages", value = "English")
        }
    }

@ThemePreviews
@Composable
private fun ListRowActionsPreview() =
    PreviewSurface {
        ListGroup {
            ListRow("Sign out", icon = IconSet.SignOut, tone = ListRowTone.PRIMARY, onClick = {})
            ListDivider()
            ListRow("Delete account", icon = IconSet.Error, tone = ListRowTone.DESTRUCTIVE, onClick = {})
        }
    }

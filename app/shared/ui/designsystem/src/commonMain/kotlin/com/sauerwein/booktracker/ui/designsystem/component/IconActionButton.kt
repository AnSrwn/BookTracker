package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.resources.Res
import com.sauerwein.booktracker.ui.designsystem.resources.loading
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import org.jetbrains.compose.resources.stringResource

/**
 * An icon-only action with a 48 dp touch target. `filled` for the main one, e.g. scan in the search
 * field. While [loading], the indicator replaces the icon and taps do nothing.
 */
@Composable
fun IconActionButton(
    icon: IconToken,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val colors = BookTrackerTheme.colors
    val busy = stringResource(Res.string.loading)
    val frame =
        modifier.size(Sizes.touchTarget).semantics {
            this.contentDescription = contentDescription
            if (loading) stateDescription = busy
        }
    val content: @Composable () -> Unit = {
        if (loading) {
            ProgressIndicator(Modifier, Sizes.progressInline, LocalContentColor.current, describe = false)
        } else {
            IconImage(icon, contentDescription = null)
        }
    }
    if (filled) {
        FilledIconButton(
            onClick = guardedClick(loading, onClick),
            modifier = frame,
            enabled = enabled,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
            content = content,
        )
    } else {
        IconButton(
            onClick = guardedClick(loading, onClick),
            modifier = frame,
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(contentColor = colors.onSurface),
            content = content,
        )
    }
}

@ThemePreviews
@Composable
private fun IconActionButtonPreview() =
    PreviewSurface {
        Row {
            IconActionButton(IconSet.Back, "Back", onClick = {})
            IconActionButton(IconSet.Scan, "Scan barcode", onClick = {}, filled = true)
        }
    }

@ThemePreviews
@Composable
private fun IconActionButtonDisabledPreview() =
    PreviewSurface {
        Row {
            IconActionButton(IconSet.Back, "Back", onClick = {}, enabled = false)
            IconActionButton(IconSet.Scan, "Scan barcode", onClick = {}, filled = true, enabled = false)
        }
    }

@ThemePreviews
@Composable
private fun IconActionButtonLoadingPreview() =
    PreviewSurface {
        Row {
            IconActionButton(IconSet.Check, "Save", onClick = {}, loading = true)
            IconActionButton(IconSet.Scan, "Scan barcode", onClick = {}, filled = true, loading = true)
        }
    }

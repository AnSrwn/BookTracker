package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme

/** A text-only action inside content or a dialog, e.g. "Remove cover". */
@Composable
fun InlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ButtonSize = ButtonSize.SMALL,
    icon: IconToken? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    loading: Boolean = false,
    loadingLabel: String? = null,
) {
    val colors = BookTrackerTheme.colors
    TextButton(
        onClick = guardedClick(loading, onClick),
        modifier = modifier.buttonFrame(size, loading, loadingLabel),
        enabled = enabled,
        shapes = ButtonDefaults.shapesFor(size.height),
        contentPadding = size.contentPadding,
        colors = ButtonDefaults.textButtonColors(contentColor = if (destructive) colors.error else colors.primary),
    ) { ButtonContent(text, icon, size, loading, loadingLabel) }
}

@ThemePreviews
@Composable
private fun InlineButtonPreview() =
    PreviewSurface {
        InlineButton("Remove cover", onClick = {})
        InlineButton("Delete account", onClick = {}, destructive = true)
    }

@ThemePreviews
@Composable
private fun InlineButtonDisabledPreview() = PreviewSurface { InlineButton("Remove cover", onClick = {}, enabled = false) }

@ThemePreviews
@Composable
private fun InlineButtonLoadingPreview() =
    PreviewSurface { InlineButton("Try again", onClick = {}, loading = true, loadingLabel = "Trying again") }

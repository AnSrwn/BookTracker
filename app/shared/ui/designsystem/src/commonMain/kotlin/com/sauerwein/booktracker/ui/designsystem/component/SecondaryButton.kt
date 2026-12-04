package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme

/** A repeated or secondary action, e.g. "Add" in a list of search results. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ButtonSize = ButtonSize.SMALL,
    icon: IconToken? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingLabel: String? = null,
) {
    val colors = BookTrackerTheme.colors
    FilledTonalButton(
        onClick = guardedClick(loading, onClick),
        modifier = modifier.buttonFrame(size, loading, loadingLabel),
        enabled = enabled,
        shapes = ButtonDefaults.shapesFor(size.height),
        contentPadding = size.contentPadding,
        colors =
            ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            ),
    ) { ButtonContent(text, icon, size, loading, loadingLabel) }
}

@ThemePreviews
@Composable
private fun SecondaryButtonPreview() =
    PreviewSurface {
        SecondaryButton("Add", onClick = {}, icon = IconSet.Add)
        SecondaryButton("Add by hand", onClick = {}, size = ButtonSize.MEDIUM)
    }

@ThemePreviews
@Composable
private fun SecondaryButtonDisabledPreview() = PreviewSurface { SecondaryButton("Add", onClick = {}, enabled = false) }

@ThemePreviews
@Composable
private fun SecondaryButtonLoadingPreview() =
    PreviewSurface { SecondaryButton("Add", onClick = {}, loading = true, loadingLabel = "Adding") }

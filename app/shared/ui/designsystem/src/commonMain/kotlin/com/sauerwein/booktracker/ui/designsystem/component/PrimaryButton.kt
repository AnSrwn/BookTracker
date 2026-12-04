package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme

/** The one main action of a screen. `destructive` turns it red, for a confirmed delete. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ButtonSize = ButtonSize.MEDIUM,
    icon: IconToken? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    loading: Boolean = false,
    loadingLabel: String? = null,
) {
    val colors = BookTrackerTheme.colors
    Button(
        onClick = guardedClick(loading, onClick),
        modifier = modifier.buttonFrame(size, loading, loadingLabel),
        enabled = enabled,
        shapes = ButtonDefaults.shapesFor(size.height),
        contentPadding = size.contentPadding,
        colors =
            if (destructive) {
                ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError)
            } else {
                ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            },
    ) { ButtonContent(text, icon, size, loading, loadingLabel) }
}

@ThemePreviews
@Composable
private fun PrimaryButtonPreview() =
    PreviewSurface {
        PrimaryButton("Sign in", onClick = {})
        PrimaryButton("Add book", onClick = {}, icon = IconSet.Add)
        PrimaryButton("Add", onClick = {}, size = ButtonSize.SMALL)
    }

@ThemePreviews
@Composable
private fun PrimaryButtonDisabledPreview() = PreviewSurface { PrimaryButton("Search", onClick = {}, enabled = false) }

@ThemePreviews
@Composable
private fun PrimaryButtonLoadingPreview() =
    PreviewSurface { PrimaryButton("Sign in", onClick = {}, loading = true, loadingLabel = "Signing in") }

@ThemePreviews
@Composable
private fun PrimaryButtonDestructivePreview() =
    PreviewSurface {
        PrimaryButton("Delete", onClick = {}, destructive = true)
        PrimaryButton("Delete", onClick = {}, destructive = true, loading = true, loadingLabel = "Deleting")
    }

package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes

/** Every other action next to a primary one, e.g. "Create account" or "Scan another". */
@Composable
fun TertiaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ButtonSize = ButtonSize.MEDIUM,
    icon: IconToken? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingLabel: String? = null,
) {
    val colors = BookTrackerTheme.colors
    OutlinedButton(
        onClick = guardedClick(loading, onClick),
        modifier = modifier.buttonFrame(size, loading, loadingLabel),
        enabled = enabled,
        shapes = ButtonDefaults.shapesFor(size.height),
        contentPadding = size.contentPadding,
        border = BorderStroke(Sizes.border, if (enabled) colors.outline else colors.divider),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
    ) { ButtonContent(text, icon, size, loading, loadingLabel) }
}

@ThemePreviews
@Composable
private fun TertiaryButtonPreview() =
    PreviewSurface {
        TertiaryButton("Add by hand", onClick = {})
        TertiaryButton("Scan", onClick = {}, icon = IconSet.Scan, size = ButtonSize.SMALL)
    }

@ThemePreviews
@Composable
private fun TertiaryButtonDisabledPreview() = PreviewSurface { TertiaryButton("Scan barcode", onClick = {}, enabled = false) }

@ThemePreviews
@Composable
private fun TertiaryButtonLoadingPreview() =
    PreviewSurface { TertiaryButton("Sign out", onClick = {}, loading = true, loadingLabel = "Signing out") }

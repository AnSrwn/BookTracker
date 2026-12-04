package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme

/**
 * Asks before an action. Usually the action is the filled button. With [destructive], Cancel is the
 * filled button and the action a red text button, so the safe choice is the easy one.
 */
@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
    confirmLoading: Boolean = false,
    confirmLoadingLabel: String? = null,
) {
    val colors = BookTrackerTheme.colors
    val roles = dialogButtonRoles(destructive)

    // A running action cannot be cancelled halfway, so the dialog stays until it ends
    val dismiss = { if (!confirmLoading) onDismiss() }

    @Composable
    fun DialogButton(slot: DialogSlot) {
        val confirm = slot.action == DialogAction.CONFIRM
        val label = if (confirm) confirmLabel else dismissLabel
        val onClick = if (confirm) onConfirm else dismiss
        val state = dialogButtonState(slot.action, confirmLoading)
        val loading = state.loading
        val enabled = state.enabled
        val loadingLabel = if (confirm) confirmLoadingLabel else null
        when (slot.style) {
            DialogButtonStyle.FILLED -> {
                PrimaryButton(label, onClick, size = ButtonSize.SMALL, enabled = enabled, loading = loading, loadingLabel = loadingLabel)
            }

            DialogButtonStyle.INLINE -> {
                InlineButton(label, onClick, enabled = enabled, loading = loading, loadingLabel = loadingLabel)
            }

            DialogButtonStyle.INLINE_DESTRUCTIVE -> {
                InlineButton(label, onClick, enabled = enabled, destructive = true, loading = loading, loadingLabel = loadingLabel)
            }
        }
    }

    AlertDialog(
        onDismissRequest = dismiss,
        // Material puts confirmButton at the end and dismissButton before it
        confirmButton = { DialogButton(roles.end) },
        modifier = modifier,
        dismissButton = { DialogButton(roles.start) },
        title = { TitleText(title) },
        text = { BodyText(text, tone = TextTone.MUTED) },
        shape = BookTrackerTheme.shapes.extraLarge,
        containerColor = colors.surface,
        titleContentColor = colors.onSurface,
        textContentColor = colors.onSurfaceMuted,
        properties = DialogProperties(dismissOnBackPress = !confirmLoading, dismissOnClickOutside = !confirmLoading),
    )
}

internal enum class DialogAction { CONFIRM, DISMISS }

internal enum class DialogButtonStyle { FILLED, INLINE, INLINE_DESTRUCTIVE }

internal data class DialogSlot(
    val action: DialogAction,
    val style: DialogButtonStyle,
)

/** [end] is the button at the end of the row, where people look for the main choice. */
internal data class DialogButtonRoles(
    val start: DialogSlot,
    val end: DialogSlot,
)

internal data class DialogButtonState(
    val enabled: Boolean,
    val loading: Boolean,
)

// A running action cannot be cancelled halfway, so Cancel waits until it ends
internal fun dialogButtonState(
    action: DialogAction,
    confirmLoading: Boolean,
): DialogButtonState =
    when (action) {
        DialogAction.CONFIRM -> DialogButtonState(enabled = true, loading = confirmLoading)
        DialogAction.DISMISS -> DialogButtonState(enabled = !confirmLoading, loading = false)
    }

internal fun dialogButtonRoles(destructive: Boolean): DialogButtonRoles =
    if (destructive) {
        DialogButtonRoles(
            start = DialogSlot(DialogAction.CONFIRM, DialogButtonStyle.INLINE_DESTRUCTIVE),
            end = DialogSlot(DialogAction.DISMISS, DialogButtonStyle.FILLED),
        )
    } else {
        DialogButtonRoles(
            start = DialogSlot(DialogAction.DISMISS, DialogButtonStyle.INLINE),
            end = DialogSlot(DialogAction.CONFIRM, DialogButtonStyle.FILLED),
        )
    }

@ThemePreviews
@Composable
private fun ConfirmDialogPreview() =
    ScreenPreview {
        ConfirmDialog(
            title = "Remove book?",
            text = "It leaves your bookshelf. You can add it again later.",
            confirmLabel = "Remove",
            onConfirm = {},
            dismissLabel = "Cancel",
            onDismiss = {},
        )
    }

@ThemePreviews
@Composable
private fun ConfirmDialogDestructivePreview() =
    ScreenPreview {
        ConfirmDialog(
            title = "Delete account?",
            text = "Your books and your account are deleted. This cannot be undone.",
            confirmLabel = "Delete account",
            onConfirm = {},
            dismissLabel = "Cancel",
            onDismiss = {},
            destructive = true,
        )
    }

@ThemePreviews
@Composable
private fun ConfirmDialogLoadingPreview() =
    ScreenPreview {
        ConfirmDialog(
            title = "Delete account?",
            text = "Your books and your account are deleted. This cannot be undone.",
            confirmLabel = "Delete account",
            onConfirm = {},
            dismissLabel = "Cancel",
            onDismiss = {},
            destructive = true,
            confirmLoading = true,
            confirmLoadingLabel = "Deleting",
        )
    }

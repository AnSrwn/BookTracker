package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** A short message at the bottom of the screen, with an optional action such as "Try again". */
@Composable
fun MessageBar(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    val colors = BookTrackerTheme.colors
    Snackbar(
        // MessageBarHost already announces the message; a second live region would read it twice
        modifier = modifier,
        action =
            actionLabel?.let {
                {
                    TextButton(
                        onClick = onAction,
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.inversePrimary),
                    ) { LabelText(it) }
                }
            },
        shape = BookTrackerTheme.shapes.medium,
        containerColor = colors.inverseSurface,
        contentColor = colors.onInverseSurface,
    ) { BodyText(message) }
}

enum class MessageBarResult { DISMISSED, ACTION_PERFORMED }

/** Queues the messages a [MessageBarHost] shows, one at a time. */
@Stable
class MessageBarHostState {
    internal val delegate = SnackbarHostState()

    /** Shows [message] and suspends until it is gone. */
    suspend fun show(
        message: String,
        actionLabel: String? = null,
    ): MessageBarResult =
        when (delegate.showSnackbar(message, actionLabel, duration = messageDuration(actionLabel))) {
            SnackbarResult.Dismissed -> MessageBarResult.DISMISSED
            SnackbarResult.ActionPerformed -> MessageBarResult.ACTION_PERFORMED
        }
}

/** A message with an action stays longer, so there is time to tap it. */
internal fun messageDuration(actionLabel: String?): SnackbarDuration =
    if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Long

@Composable
fun rememberMessageBarHostState(): MessageBarHostState = remember { MessageBarHostState() }

@Composable
fun MessageBarHost(
    state: MessageBarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = state.delegate, modifier = modifier) { data ->
        MessageBar(
            message = data.visuals.message,
            // Keeps the bar off the screen edges
            modifier = Modifier.padding(Spacing.s),
            actionLabel = data.visuals.actionLabel,
            onAction = data::performAction,
        )
    }
}

@ThemePreviews
@Composable
private fun MessageBarPreview() = PreviewSurface { MessageBar("Book added") }

@ThemePreviews
@Composable
private fun MessageBarWithActionPreview() = PreviewSurface { MessageBar("Could not load your books", actionLabel = "Try again") }

@ThemePreviews
@Composable
private fun MessageBarHostPreview() =
    PreviewSurface {
        val state = rememberMessageBarHostState()
        LaunchedEffect(state) { state.show("Book added") }
        MessageBarHost(state)
    }

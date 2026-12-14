package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

@Immutable
class MessageAction(
    val label: String,
    val onClick: () -> Unit,
    val loading: Boolean = false,
    val loadingLabel: String? = null,
    /** False for a side step, e.g. to search elsewhere. */
    val isPrimary: Boolean = true,
)

/**
 * Fills the screen when there is nothing to show: empty, error or offline. It scrolls when the
 * screen is too small, so the button is always reachable.
 *
 * @param isInList True as an item of a list, which scrolls itself.
 */
@Composable
fun MessageState(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    showIllustration: Boolean = true,
    action: MessageAction? = null,
    isInList: Boolean = false,
) {
    // The scroll keeps the height of the screen as the minimum, so a short message stays centered
    val container = if (isInList) modifier else modifier.fillMaxSize().verticalScroll(rememberScrollState())

    CenteredColumn(container) {
        if (showIllustration) SpotIllustration()
        TitleText(title, textAlign = TextAlign.Center)
        BodyText(text, tone = TextTone.MUTED, textAlign = TextAlign.Center)
        if (action != null) {
            MessageActionButton(action, Modifier.padding(top = Spacing.xs))
        }
    }
}

@Composable
private fun MessageActionButton(
    action: MessageAction,
    modifier: Modifier,
) {
    if (action.isPrimary) {
        PrimaryButton(action.label, action.onClick, modifier, loading = action.loading, loadingLabel = action.loadingLabel)
    } else {
        SecondaryButton(
            text = action.label,
            onClick = action.onClick,
            modifier = modifier,
            size = ButtonSize.MEDIUM,
            loading = action.loading,
            loadingLabel = action.loadingLabel,
        )
    }
}

/** Fills the screen while its content loads for the first time. */
@Composable
fun LoadingState(
    modifier: Modifier = Modifier,
    text: String? = null,
) {
    CenteredColumn(modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        ProgressIndicator(size = ProgressSize.SCREEN)
        if (text != null) BodyText(text, tone = TextTone.MUTED, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CenteredColumn(
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(Spacing.screen),
        verticalArrangement = Arrangement.spacedBy(Spacing.s, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}

@ThemePreviews
@Composable
private fun MessageStateEmptyPreview() =
    ScreenPreview { MessageState("No books yet", "Books you add show up here.", action = MessageAction("Add a book", onClick = {})) }

@ThemePreviews
@Composable
private fun MessageStateErrorPreview() =
    ScreenPreview {
        MessageState("No connection", "Check your internet and try again.", action = MessageAction("Try again", onClick = {}))
    }

@ThemePreviews
@Composable
private fun MessageStateActionLoadingPreview() =
    ScreenPreview {
        MessageState(
            title = "No connection",
            text = "Check your internet and try again.",
            action = MessageAction("Try again", onClick = {}, loading = true, loadingLabel = "Trying again"),
        )
    }

@ThemePreviews
@Composable
private fun MessageStateTextOnlyPreview() =
    ScreenPreview { MessageState("No results", "Try another title or author.", showIllustration = false) }

@ThemePreviews
@Composable
private fun MessageStateSecondaryActionPreview() =
    ScreenPreview {
        MessageState(
            title = "No results",
            text = "Try another title or author.",
            showIllustration = false,
            action = MessageAction("Search all books", onClick = {}, isPrimary = false),
        )
    }

@ThemePreviews
@Composable
private fun MessageStateSmallScreenPreview() =
    ScreenPreview {
        MessageState(
            title = "No connection",
            text = "Check your internet and try again.",
            modifier = Modifier.height(220.dp),
            action = MessageAction("Try again", onClick = {}),
        )
    }

@ThemePreviews
@Composable
private fun MessageStateInListPreview() =
    ScreenPreview { MessageState("No results", "Try another title or author.", showIllustration = false, isInList = true) }

@ThemePreviews
@Composable
private fun LoadingStatePreview() = ScreenPreview { LoadingState(text = "Loading your books") }

@ThemePreviews
@Composable
private fun LoadingStateWithoutTextPreview() = ScreenPreview { LoadingState() }

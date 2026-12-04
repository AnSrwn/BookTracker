package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.sauerwein.booktracker.ui.designsystem.resources.Res
import com.sauerwein.booktracker.ui.designsystem.resources.loading
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import org.jetbrains.compose.resources.stringResource

enum class ButtonSize(
    internal val height: Dp,
    internal val progress: Dp,
    padding: Dp,
) {
    SMALL(Sizes.buttonSmall, Sizes.buttonProgressSmall, Sizes.buttonPaddingSmall),
    MEDIUM(Sizes.buttonMedium, Sizes.buttonProgressMedium, Sizes.buttonPaddingMedium),
    ;

    internal val contentPadding = PaddingValues(horizontal = padding, vertical = Spacing.xs)
}

internal val ButtonSize.labelStyle: TextStyle
    @Composable get() =
        when (this) {
            ButtonSize.SMALL -> BookTrackerTheme.typography.label
            ButtonSize.MEDIUM -> BookTrackerTheme.typography.labelLarge
        }

/** While loading, a tap does nothing, so an action cannot start twice. */
internal fun guardedClick(
    loading: Boolean,
    onClick: () -> Unit,
): () -> Unit = { if (!loading) onClick() }

/** Only a button that can load keeps room for the loading content; one that loads shows it anyway. */
internal fun reservesLoadingSpace(
    loading: Boolean,
    loadingLabel: String?,
) = loading || loadingLabel != null

/** A loading label already says the button is busy; without one, screen readers hear "Loading". */
internal fun needsBusyDescription(
    loading: Boolean,
    loadingLabel: String?,
) = loading && loadingLabel == null

/** Says "Loading" to screen readers when the label does not change while loading. */
@Composable
internal fun Modifier.buttonFrame(
    size: ButtonSize,
    loading: Boolean,
    loadingLabel: String?,
): Modifier {
    val busy = stringResource(Res.string.loading)
    return heightIn(min = size.height)
        .semantics { if (needsBusyDescription(loading, loadingLabel)) stateDescription = busy }
}

// A button that can load (it has a loading label) lays out both contents on top of each other and
// shows one, so it keeps the width of the wider one when loading starts or ends. A button that
// never loads reserves no room for the indicator.
@Composable
internal fun ButtonContent(
    text: String,
    icon: IconToken?,
    size: ButtonSize,
    loading: Boolean,
    loadingLabel: String?,
) {
    Box(contentAlignment = Alignment.Center) {
        ButtonRow(shown = !loading) {
            if (icon != null) IconImage(icon, contentDescription = null, size = IconSize.SMALL)
            RoleText(text = text, style = size.labelStyle, maxLines = 1)
        }
        if (reservesLoadingSpace(loading, loadingLabel)) LoadingRow(size, loading, loadingLabel ?: text)
    }
}

@Composable
private fun LoadingRow(
    size: ButtonSize,
    loading: Boolean,
    label: String,
) {
    ButtonRow(shown = loading) {
        // While hidden, an empty box of the same size keeps the place without running the animation
        if (loading) {
            ProgressIndicator(Modifier, size.progress, LocalContentColor.current, describe = false)
        } else {
            Box(Modifier.size(size.progress))
        }
        RoleText(text = label, style = size.labelStyle, maxLines = 1)
    }
}

@Composable
private fun ButtonRow(
    shown: Boolean,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = if (shown) Modifier else Modifier.alpha(0f).clearAndSetSemantics {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) { content() }
}

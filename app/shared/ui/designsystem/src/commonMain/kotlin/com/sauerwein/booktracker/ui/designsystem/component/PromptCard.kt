package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** A card that invites the user to the main action of a screen, e.g. "Scan a barcode". */
@Composable
fun PromptCard(
    title: String,
    text: String,
    buttonLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: IconToken? = null,
    enabled: Boolean = true,
) {
    ContentCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(Spacing.l),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            TitleText(title)
            BodyText(text, tone = TextTone.MUTED)
            PrimaryButton(
                text = buttonLabel,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
                icon = icon,
                enabled = enabled,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PromptCardPreview() =
    PreviewSurface {
        PromptCard(
            title = "Scan a barcode",
            text = "Point the camera at the back of the book. The fastest way to add it.",
            buttonLabel = "Scan barcode",
            onClick = {},
            icon = IconSet.Scan,
        )
    }

@ThemePreviews
@Composable
private fun PromptCardDisabledPreview() =
    PreviewSurface {
        PromptCard(
            title = "Scan a barcode",
            text = "Point the camera at the back of the book. The fastest way to add it.",
            buttonLabel = "Scan barcode",
            onClick = {},
            icon = IconSet.Scan,
            enabled = false,
        )
    }

package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** A fact about something, e.g. "Pages 288". Goes into a [ListGroup]. */
@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = Spacing.m, vertical = Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        BodyText(label, tone = TextTone.MUTED)
        BodyText(value, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
    }
}

@ThemePreviews
@Composable
private fun DetailRowPreview() =
    PreviewSurface {
        ListGroup {
            DetailRow("Publisher", "Suhrkamp")
            ListDivider()
            DetailRow("Pages", "288")
        }
    }

@ThemePreviews
@Composable
private fun DetailRowLongValuePreview() =
    PreviewSurface {
        ListGroup { DetailRow("Publisher", "Deutsche Verlags-Anstalt in der Penguin Random House Verlagsgruppe GmbH") }
    }

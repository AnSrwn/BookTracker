package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** What a [BookResultRow] offers at its end. */
@Immutable
sealed interface ResultAction {
    class Add(
        val label: String,
        val onClick: () -> Unit,
    ) : ResultAction

    /** [label] is shown while the book is added, e.g. "Adding". */
    class Adding(
        val label: String,
    ) : ResultAction

    /** The book is on the shelf, e.g. "Added" or "In your books". */
    class Done(
        val label: String,
    ) : ResultAction
}

/** A found book with what the user can do with it. [meta] is a line such as "Hermann Hesse · 1974 · German". */
@Composable
fun BookResultRow(
    title: String,
    meta: String?,
    coverUrl: String?,
    /** Null if the book can't be added. */
    action: ResultAction?,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    ContentCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(Spacing.s),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(coverUrl)

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                ListTitleText(title)
                if (meta != null) CaptionText(meta, maxLines = 2)
                if (badge != null) StatusBadge(badge)
            }

            if (action != null) ResultActionContent(action)
        }
    }
}

@Composable
private fun ResultActionContent(action: ResultAction) {
    when (action) {
        is ResultAction.Add -> {
            SecondaryButton(text = action.label, onClick = action.onClick, icon = IconSet.Add)
        }

        is ResultAction.Adding -> {
            SecondaryButton(text = action.label, onClick = {}, loading = true, loadingLabel = action.label)
        }

        is ResultAction.Done -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                IconImage(IconSet.Check, contentDescription = null, tone = IconTone.PRIMARY, size = IconSize.SMALL)
                LabelText(action.label, tone = TextTone.PRIMARY)
            }
        }
    }
}

@ThemePreviews
@Composable
private fun BookResultRowAddPreview() =
    PreviewSurface {
        BookResultRow(
            "Der Steppenwolf",
            meta = "Hermann Hesse · 1974 · German",
            coverUrl = null,
            action = ResultAction.Add("Add", onClick = {}),
        )
    }

@ThemePreviews
@Composable
private fun BookResultRowAddingPreview() =
    PreviewSurface {
        BookResultRow("Der Steppenwolf", meta = "Hermann Hesse · 1974 · German", coverUrl = null, action = ResultAction.Adding("Adding"))
    }

@ThemePreviews
@Composable
private fun BookResultRowDonePrivatePreview() =
    PreviewSurface {
        BookResultRow("Steppenwolf notes", meta = null, coverUrl = null, action = ResultAction.Done("In your books"), badge = "Private")
    }

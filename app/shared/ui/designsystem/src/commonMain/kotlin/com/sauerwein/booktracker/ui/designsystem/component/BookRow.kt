package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

/** A book in a list. [badge] marks a state, e.g. "Private". */
@Composable
fun BookRow(
    title: String,
    author: String?,
    coverUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    ContentCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(Spacing.s),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(coverUrl)

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                ListTitleText(title)
                if (author != null) CaptionText(author, maxLines = 1)
                if (badge != null) StatusBadge(badge)
            }

            IconImage(IconSet.ChevronRight, contentDescription = null, tone = IconTone.MUTED, size = IconSize.SMALL)
        }
    }
}

@ThemePreviews
@Composable
private fun BookRowPreview() = PreviewSurface { BookRow("Der Steppenwolf", author = "Hermann Hesse", coverUrl = null, onClick = {}) }

@ThemePreviews
@Composable
private fun BookRowPrivateWithoutAuthorPreview() =
    PreviewSurface { BookRow("Family recipes", author = null, coverUrl = null, onClick = {}, badge = "Private") }

@ThemePreviews
@Composable
private fun BookRowLongTextsPreview() =
    PreviewSurface {
        BookRow(
            title = "The Strange Case of Dr Jekyll and Mr Hyde and Other Tales of Terror from the Nineteenth Century",
            author = "Robert Louis Stevenson, Robert Mighall, Someone Else",
            coverUrl = null,
            onClick = {},
            badge = "Private",
        )
    }

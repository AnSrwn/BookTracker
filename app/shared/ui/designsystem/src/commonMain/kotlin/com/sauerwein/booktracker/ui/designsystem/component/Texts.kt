package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme

enum class TextTone { DEFAULT, MUTED, PRIMARY, ERROR }

@Composable
fun DisplayText(
    text: String,
    modifier: Modifier = Modifier,
    tone: TextTone = TextTone.DEFAULT,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) = RoleText(text, BookTrackerTheme.typography.display, modifier, tone, textAlign, maxLines)

@Composable
fun HeadlineText(
    text: String,
    modifier: Modifier = Modifier,
    tone: TextTone = TextTone.DEFAULT,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) = RoleText(text, BookTrackerTheme.typography.headline, modifier, tone, textAlign, maxLines)

@Composable
fun TitleText(
    text: String,
    modifier: Modifier = Modifier,
    tone: TextTone = TextTone.DEFAULT,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) = RoleText(text, BookTrackerTheme.typography.title, modifier, tone, textAlign, maxLines)

@Composable
fun ListTitleText(
    text: String,
    modifier: Modifier = Modifier,
    tone: TextTone = TextTone.DEFAULT,
    textAlign: TextAlign? = null,
    maxLines: Int = 2,
) = RoleText(text, BookTrackerTheme.typography.listTitle, modifier, tone, textAlign, maxLines)

@Composable
fun BodyText(
    text: String,
    modifier: Modifier = Modifier,
    tone: TextTone = TextTone.DEFAULT,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) = RoleText(text, BookTrackerTheme.typography.body, modifier, tone, textAlign, maxLines)

@Composable
fun LabelText(
    text: String,
    modifier: Modifier = Modifier,
    tone: TextTone = TextTone.DEFAULT,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) = RoleText(text, BookTrackerTheme.typography.label, modifier, tone, textAlign, maxLines)

@Composable
fun CaptionText(
    text: String,
    modifier: Modifier = Modifier,
    tone: TextTone = TextTone.MUTED,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) = RoleText(text, BookTrackerTheme.typography.caption, modifier, tone, textAlign, maxLines)

@Composable
fun OverlineText(
    text: String,
    modifier: Modifier = Modifier,
    tone: TextTone = TextTone.MUTED,
    textAlign: TextAlign? = null,
) = RoleText(text.uppercase(), BookTrackerTheme.typography.overline, modifier, tone, textAlign, maxLines = 1)

@Composable
internal fun RoleText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    tone: TextTone = TextTone.DEFAULT,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        modifier = modifier,
        style = style,
        color = tone.color(),
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

// DEFAULT keeps the content color of the surrounding container, e.g. a button or a message bar
@Composable
internal fun TextTone.color(): Color =
    when (this) {
        TextTone.DEFAULT -> Color.Unspecified
        TextTone.MUTED -> BookTrackerTheme.colors.onSurfaceMuted
        TextTone.PRIMARY -> BookTrackerTheme.colors.primary
        TextTone.ERROR -> BookTrackerTheme.colors.error
    }

@ThemePreviews
@Composable
private fun TextRolesPreview() =
    PreviewSurface {
        DisplayText("BookTracker")
        HeadlineText("My books")
        TitleText("Der Steppenwolf")
        ListTitleText("Momo")
        BodyText("Point the camera at the barcode on the back of the book.")
        LabelText("Add by hand")
        CaptionText("Hermann Hesse · 1974 · German")
        OverlineText("Recently added")
    }

@ThemePreviews
@Composable
private fun TextTonesPreview() =
    PreviewSurface {
        BodyText("Default")
        BodyText("Muted", tone = TextTone.MUTED)
        BodyText("Primary", tone = TextTone.PRIMARY)
        BodyText("Error", tone = TextTone.ERROR)
        ListTitleText("A very long book title that does not fit on two lines and ends with an ellipsis somewhere")
    }

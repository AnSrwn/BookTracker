package com.sauerwein.booktracker.ui.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import com.sauerwein.booktracker.ui.designsystem.resources.Res
import com.sauerwein.booktracker.ui.designsystem.resources.figtree_bold
import com.sauerwein.booktracker.ui.designsystem.resources.figtree_regular
import com.sauerwein.booktracker.ui.designsystem.resources.figtree_semibold
import com.sauerwein.booktracker.ui.designsystem.resources.literata_semibold
import org.jetbrains.compose.resources.Font

@Immutable
internal data class BookTrackerTypography(
    val display: TextStyle,
    val headline: TextStyle,
    val headlineSmall: TextStyle,
    val title: TextStyle,
    val listTitle: TextStyle,
    val body: TextStyle,
    val labelLarge: TextStyle,
    val label: TextStyle,
    val fieldLabel: TextStyle,
    val caption: TextStyle,
    val captionStrong: TextStyle,
    val overline: TextStyle,
    val tab: TextStyle,
    val tabSelected: TextStyle,
)

internal fun bookTrackerTypography(
    serif: FontFamily,
    sans: FontFamily,
): BookTrackerTypography {
    fun style(
        family: FontFamily,
        weight: FontWeight,
        size: TextUnit,
        lineHeight: TextUnit,
        letterSpacing: TextUnit = LetterSpacings.normal,
    ) = TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size,
        lineHeight = lineHeight,
        letterSpacing = letterSpacing,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
    return BookTrackerTypography(
        display = style(serif, FontWeight.SemiBold, FontSizes.display, LineHeights.display),
        headline = style(serif, FontWeight.SemiBold, FontSizes.headline, LineHeights.headline),
        headlineSmall = style(serif, FontWeight.SemiBold, FontSizes.headlineSmall, LineHeights.headlineSmall),
        title = style(serif, FontWeight.SemiBold, FontSizes.title, LineHeights.title),
        listTitle = style(serif, FontWeight.SemiBold, FontSizes.listTitle, LineHeights.listTitle),
        body = style(sans, FontWeight.Normal, FontSizes.body, LineHeights.body),
        labelLarge = style(sans, FontWeight.Bold, FontSizes.labelLarge, LineHeights.labelLarge),
        label = style(sans, FontWeight.Bold, FontSizes.label, LineHeights.label),
        fieldLabel = style(sans, FontWeight.SemiBold, FontSizes.fieldLabel, LineHeights.fieldLabel),
        caption = style(sans, FontWeight.Normal, FontSizes.caption, LineHeights.caption),
        captionStrong = style(sans, FontWeight.SemiBold, FontSizes.caption, LineHeights.caption),
        overline = style(sans, FontWeight.Bold, FontSizes.overline, LineHeights.overline, LetterSpacings.overline),
        tab = style(sans, FontWeight.SemiBold, FontSizes.tab, LineHeights.tab),
        tabSelected = style(sans, FontWeight.Bold, FontSizes.tab, LineHeights.tab),
    )
}

@Composable
internal fun rememberBookTrackerTypography(): BookTrackerTypography {
    val serif = FontFamily(Font(Res.font.literata_semibold, FontWeight.SemiBold))
    val sans =
        FontFamily(
            Font(Res.font.figtree_regular, FontWeight.Normal),
            Font(Res.font.figtree_semibold, FontWeight.SemiBold),
            Font(Res.font.figtree_bold, FontWeight.Bold),
        )
    return bookTrackerTypography(serif, sans)
}

internal fun BookTrackerTypography.toMaterial() =
    Typography(
        displayLarge = display,
        displayMedium = display,
        displaySmall = headline,
        headlineLarge = headline,
        headlineMedium = headline,
        headlineSmall = headlineSmall,
        titleLarge = title,
        titleMedium = listTitle,
        titleSmall = listTitle,
        bodyLarge = body,
        bodyMedium = body,
        bodySmall = caption,
        labelLarge = label,
        labelMedium = tab,
        labelSmall = tab,
    )

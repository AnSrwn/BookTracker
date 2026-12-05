package com.sauerwein.booktracker.ui.designsystem.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals

/** The values of the "Design system" board in the mockups. */
class TokenTest {
    private val typography = bookTrackerTypography(FontFamily.Serif, FontFamily.SansSerif)

    private class Expected(
        val style: TextStyle,
        val family: FontFamily,
        val weight: FontWeight,
        val size: TextUnit,
        val lineHeight: TextUnit,
    )

    private val serif = FontFamily.Serif
    private val sans = FontFamily.SansSerif

    private val styles =
        with(typography) {
            mapOf(
                "display" to Expected(display, serif, FontWeight.SemiBold, FontSizes.display, LineHeights.display),
                "headline" to Expected(headline, serif, FontWeight.SemiBold, FontSizes.headline, LineHeights.headline),
                "title" to Expected(title, serif, FontWeight.SemiBold, FontSizes.title, LineHeights.title),
                "listTitle" to Expected(listTitle, serif, FontWeight.SemiBold, FontSizes.listTitle, LineHeights.listTitle),
                "body" to Expected(body, sans, FontWeight.Normal, FontSizes.body, LineHeights.body),
                "labelLarge" to Expected(labelLarge, sans, FontWeight.Bold, FontSizes.labelLarge, LineHeights.labelLarge),
                "label" to Expected(label, sans, FontWeight.Bold, FontSizes.label, LineHeights.label),
                "fieldLabel" to Expected(fieldLabel, sans, FontWeight.SemiBold, FontSizes.fieldLabel, LineHeights.fieldLabel),
                "caption" to Expected(caption, sans, FontWeight.Normal, FontSizes.caption, LineHeights.caption),
                "captionStrong" to Expected(captionStrong, sans, FontWeight.SemiBold, FontSizes.caption, LineHeights.caption),
                "overline" to Expected(overline, sans, FontWeight.Bold, FontSizes.overline, LineHeights.overline),
                "tab" to Expected(tab, sans, FontWeight.SemiBold, FontSizes.tab, LineHeights.tab),
                "tabSelected" to Expected(tabSelected, sans, FontWeight.Bold, FontSizes.tab, LineHeights.tab),
            )
        }

    @Test
    fun fontSizesFollowTheScale() {
        assertEquals(
            listOf(40.sp, 32.sp, 24.sp, 16.sp, 16.sp, 16.sp, 14.sp, 14.sp, 14.sp, 12.sp, 12.sp),
            with(FontSizes) {
                listOf(display, headline, title, listTitle, body, labelLarge, label, fieldLabel, caption, overline, tab)
            },
        )
        assertEquals(
            listOf(48.sp, 40.sp, 32.sp, 22.sp, 24.sp, 24.sp, 20.sp, 20.sp, 20.sp, 16.sp, 16.sp),
            with(LineHeights) {
                listOf(display, headline, title, listTitle, body, labelLarge, label, fieldLabel, caption, overline, tab)
            },
        )
    }

    @Test
    fun everyTextStyleTakesFamilyWeightAndSizesFromTheTokens() {
        styles.forEach { (name, expected) ->
            assertEquals(expected.family, expected.style.fontFamily, "$name family")
            assertEquals(expected.weight, expected.style.fontWeight, "$name weight")
            assertEquals(expected.size, expected.style.fontSize, "$name size")
            assertEquals(expected.lineHeight, expected.style.lineHeight, "$name line height")
        }
    }

    @Test
    fun onlyTheOverlineIsSpacedOut() {
        styles.forEach { (name, expected) ->
            val spacing = if (name == "overline") LetterSpacings.overline else LetterSpacings.normal
            assertEquals(spacing, expected.style.letterSpacing, name)
        }
    }

    @Test
    fun spacingFollowsTheScale() {
        assertEquals(
            listOf(4.dp, 8.dp, 12.dp, 16.dp, 20.dp, 24.dp, 32.dp, 48.dp),
            with(Spacing) { listOf(xxs, xs, s, m, l, xl, xxl, xxxl) },
        )
        assertEquals(listOf(20.dp, 16.dp, 8.dp), with(Spacing) { listOf(screen, section, list) })
    }

    @Test
    fun cornerRadiiMatchTheBoardAndReachMaterial() {
        assertEquals(listOf(10.dp, 16.dp, 24.dp, 28.dp), with(CornerRadii) { listOf(small, medium, large, extraLarge) })
        val shapes = BookTrackerShapes()
        val material = shapes.toMaterial()
        assertEquals(
            listOf(shapes.small, shapes.small, shapes.medium, shapes.large, shapes.extraLarge),
            with(material) { listOf(extraSmall, small, medium, large, extraLarge) },
        )
    }

    @Test
    fun sizesMatchTheBoard() {
        with(Sizes) {
            assertEquals(48.dp, touchTarget)
            assertEquals(56.dp, fieldHeight)
            assertEquals(listOf(40.dp, 18.dp, 18.dp), listOf(buttonSmall, buttonPaddingSmall, buttonProgressSmall))
            assertEquals(listOf(56.dp, 26.dp, 24.dp), listOf(buttonMedium, buttonPaddingMedium, buttonProgressMedium))
            assertEquals(listOf(16.dp, 18.dp, 24.dp), listOf(iconTiny, iconSmall, icon))
        }
    }
}

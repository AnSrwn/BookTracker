package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.sauerwein.booktracker.ui.designsystem.preview.PreviewSurface
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.resources.Res
import com.sauerwein.booktracker.ui.designsystem.resources.ic_account
import com.sauerwein.booktracker.ui.designsystem.resources.ic_account_outlined
import com.sauerwein.booktracker.ui.designsystem.resources.ic_add
import com.sauerwein.booktracker.ui.designsystem.resources.ic_add_book
import com.sauerwein.booktracker.ui.designsystem.resources.ic_add_book_filled
import com.sauerwein.booktracker.ui.designsystem.resources.ic_back
import com.sauerwein.booktracker.ui.designsystem.resources.ic_bookshelf
import com.sauerwein.booktracker.ui.designsystem.resources.ic_bookshelf_filled
import com.sauerwein.booktracker.ui.designsystem.resources.ic_check
import com.sauerwein.booktracker.ui.designsystem.resources.ic_chevron_right
import com.sauerwein.booktracker.ui.designsystem.resources.ic_clear
import com.sauerwein.booktracker.ui.designsystem.resources.ic_developer
import com.sauerwein.booktracker.ui.designsystem.resources.ic_error
import com.sauerwein.booktracker.ui.designsystem.resources.ic_info
import com.sauerwein.booktracker.ui.designsystem.resources.ic_scan
import com.sauerwein.booktracker.ui.designsystem.resources.ic_search
import com.sauerwein.booktracker.ui.designsystem.resources.ic_sign_out
import com.sauerwein.booktracker.ui.designsystem.resources.ic_sort
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.designsystem.theme.Sizes
import org.jetbrains.compose.resources.DrawableResource

/**
 * An icon the design system offers. Screens pick one from [IconSet]. [symbol] is the SF Symbol
 * iOS shows where it draws the icon natively, for example in a glass bar button.
 */
@Immutable
class IconToken internal constructor(
    internal val resource: DrawableResource,
    internal val symbol: String,
)

object IconSet {
    val Back = IconToken(Res.drawable.ic_back, "chevron.backward")
    val Search = IconToken(Res.drawable.ic_search, "magnifyingglass")
    val Clear = IconToken(Res.drawable.ic_clear, "xmark")
    val Scan = IconToken(Res.drawable.ic_scan, "barcode.viewfinder")
    val Add = IconToken(Res.drawable.ic_add, "plus")
    val Check = IconToken(Res.drawable.ic_check, "checkmark")
    val Error = IconToken(Res.drawable.ic_error, "exclamationmark.circle.fill")
    val ChevronRight = IconToken(Res.drawable.ic_chevron_right, "chevron.forward")
    val Bookshelf = IconToken(Res.drawable.ic_bookshelf, "books.vertical")
    val BookshelfSelected = IconToken(Res.drawable.ic_bookshelf_filled, "books.vertical.fill")
    val AddBook = IconToken(Res.drawable.ic_add_book, "plus.circle")
    val AddBookSelected = IconToken(Res.drawable.ic_add_book_filled, "plus.circle.fill")
    val Account = IconToken(Res.drawable.ic_account_outlined, "person.crop.circle")
    val AccountSelected = IconToken(Res.drawable.ic_account, "person.crop.circle.fill")
    val OpenBook = IconToken(Res.drawable.ic_bookshelf, "book")
    val Sort = IconToken(Res.drawable.ic_sort, "arrow.up.arrow.down")
    val Info = IconToken(Res.drawable.ic_info, "info.circle")
    val SignOut = IconToken(Res.drawable.ic_sign_out, "rectangle.portrait.and.arrow.right")
    val Developer = IconToken(Res.drawable.ic_developer, "chevron.left.forwardslash.chevron.right")
}

enum class IconTone { DEFAULT, MUTED, PRIMARY, ERROR }

enum class IconSize(
    internal val dp: Dp,
) {
    TINY(Sizes.iconTiny),
    SMALL(Sizes.iconSmall),
    REGULAR(Sizes.icon),
}

@Composable
fun IconImage(
    icon: IconToken,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tone: IconTone = IconTone.DEFAULT,
    size: IconSize = IconSize.REGULAR,
) {
    Icon(
        painter = iconPainter(icon, size.dp),
        contentDescription = contentDescription,
        modifier = modifier.size(size.dp),
        tint = tone.color(),
    )
}

@Composable
private fun IconTone.color(): Color =
    when (this) {
        IconTone.DEFAULT -> LocalContentColor.current
        IconTone.MUTED -> BookTrackerTheme.colors.onSurfaceMuted
        IconTone.PRIMARY -> BookTrackerTheme.colors.primary
        IconTone.ERROR -> BookTrackerTheme.colors.error
    }

@ThemePreviews
@Composable
private fun IconSetPreview() =
    PreviewSurface {
        Row {
            listOf(
                IconSet.Back,
                IconSet.Search,
                IconSet.Clear,
                IconSet.Scan,
                IconSet.Add,
                IconSet.Check,
                IconSet.Error,
                IconSet.ChevronRight,
                IconSet.Bookshelf,
                IconSet.BookshelfSelected,
                IconSet.AddBook,
                IconSet.AddBookSelected,
                IconSet.Account,
                IconSet.AccountSelected,
                IconSet.OpenBook,
                IconSet.Sort,
            ).forEach { IconImage(it, contentDescription = null) }
        }
    }

@ThemePreviews
@Composable
private fun IconTonesAndSizesPreview() =
    PreviewSurface {
        Row {
            IconTone.entries.forEach { IconImage(IconSet.Search, contentDescription = null, tone = it) }
            IconSize.entries.forEach { IconImage(IconSet.Search, contentDescription = null, size = it) }
        }
    }

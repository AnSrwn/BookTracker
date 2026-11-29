package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.navigation.BookDetailKey
import com.sauerwein.booktracker.ui.navigation.BookshelfKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

/**
 * Orchestrates [BookshelfScreen] for [BookshelfKey]: gets [BookshelfViewModel] from Koin, passes every event to
 * it and turns its effects into navigation (D53). Koin collects it as a [ScreenDestination] (D48).
 */
@Singleton
internal class BookshelfDestination : ScreenDestination<BookshelfKey>(BookshelfKey::class) {
    @Composable
    override fun Content(
        key: BookshelfKey,
        navigator: Navigator,
    ) {
        ScreenHost(
            viewModel = koinViewModel<BookshelfViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    is BookshelfEffect.OpenBook -> navigator.navigate(BookDetailKey(effect.bookId))
                }
            },
        ) { _, onEvent -> BookshelfScreen(onEvent = onEvent) }
    }
}

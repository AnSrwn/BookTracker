package com.sauerwein.booktracker.ui.feature.bookshelf.detail

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.navigation.BookDetailKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

/**
 * Orchestrates [BookDetailScreen] for [BookDetailKey]: gets [BookDetailViewModel] from Koin, passes every event to
 * it and turns its effects into navigation (D53). Koin collects it as a [ScreenDestination] (D48).
 */
@Singleton
internal class BookDetailDestination : ScreenDestination<BookDetailKey>(BookDetailKey::class) {
    @Composable
    override fun Content(
        key: BookDetailKey,
        navigator: Navigator,
    ) {
        ScreenHost(
            viewModel = koinViewModel<BookDetailViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    BookDetailEffect.NavigateBack -> navigator.goBack()
                }
            },
        ) { _, onEvent -> BookDetailScreen(onEvent = onEvent) }
    }
}

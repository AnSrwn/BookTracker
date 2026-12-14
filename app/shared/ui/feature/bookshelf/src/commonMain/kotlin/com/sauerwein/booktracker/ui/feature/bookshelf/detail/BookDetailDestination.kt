package com.sauerwein.booktracker.ui.feature.bookshelf.detail

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.navigation.BookDetailKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton
import org.koin.core.parameter.parametersOf

@Singleton
internal class BookDetailDestination : ScreenDestination<BookDetailKey>(BookDetailKey::class) {
    @Composable
    override fun Content(
        key: BookDetailKey,
        navigator: Navigator,
    ) {
        ScreenHost(
            viewModel = koinViewModel<BookDetailViewModel> { parametersOf(key.bookId) },
            onEffect = { effect ->
                when (effect) {
                    BookDetailEffect.NavigateBack -> navigator.goBack()
                }
            },
        ) { state, onEvent -> BookDetailScreen(state = state, onEvent = onEvent) }
    }
}

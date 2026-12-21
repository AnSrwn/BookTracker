package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.common.SnackbarController
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.Res
import com.sauerwein.booktracker.ui.feature.bookshelf.resources.bookshelf_refresh_failed
import com.sauerwein.booktracker.ui.navigation.AddBookKey
import com.sauerwein.booktracker.ui.navigation.AppTab
import com.sauerwein.booktracker.ui.navigation.BookDetailKey
import com.sauerwein.booktracker.ui.navigation.BookshelfKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

@Singleton
internal class BookshelfDestination : ScreenDestination<BookshelfKey>(BookshelfKey::class) {
    @Composable
    override fun Content(
        key: BookshelfKey,
        navigator: Navigator,
    ) {
        val snackbar = koinInject<SnackbarController>()
        val scope = rememberCoroutineScope()

        ScreenHost(
            viewModel = koinViewModel<BookshelfViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    is BookshelfEffect.OpenBook -> {
                        navigator.navigate(BookDetailKey(effect.id.value))
                    }

                    BookshelfEffect.OpenAddBook -> {
                        navigator.openTab(AppTab.ADD_BOOK)
                    }

                    is BookshelfEffect.SearchCatalog -> {
                        navigator.openTab(AppTab.ADD_BOOK, AddBookKey.fresh(effect.query))
                    }

                    BookshelfEffect.ShowRefreshFailed -> {
                        scope.launch { snackbar.show(getString(Res.string.bookshelf_refresh_failed)) }
                    }
                }
            },
        ) { state, onEvent -> BookshelfScreen(state = state, onEvent = onEvent) }
    }
}

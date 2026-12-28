package com.sauerwein.booktracker.ui.feature.addbook.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.common.SnackbarController
import com.sauerwein.booktracker.ui.feature.addbook.resources.Res
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_add_by_hand
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_add_failed
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_added_message
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_not_addable
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_scan_coming_soon
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_try_again
import com.sauerwein.booktracker.ui.navigation.AddBookKey
import com.sauerwein.booktracker.ui.navigation.AppTab
import com.sauerwein.booktracker.ui.navigation.ManualBookKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton
import org.koin.core.parameter.parametersOf

@Singleton
internal class AddBookDestination : ScreenDestination<AddBookKey>(AddBookKey::class) {
    @Composable
    override fun Content(
        key: AddBookKey,
        navigator: Navigator,
    ) {
        val snackbar = koinInject<SnackbarController>()
        val scope = rememberCoroutineScope()

        ScreenHost(
            viewModel = koinViewModel<AddBookViewModel> { parametersOf(key) },
            onEffect = { effect ->
                when (effect) {
                    is AddBookEffect.ShowAdded -> {
                        scope.launch { snackbar.show(getString(Res.string.add_book_added_message, effect.title)) }
                    }

                    is AddBookEffect.ShowAddFailed -> {
                        scope.launch {
                            snackbar.show(
                                text = getString(Res.string.add_book_add_failed, effect.title),
                                actionLabel = getString(Res.string.add_book_try_again),
                                onAction = effect.retry,
                            )
                        }
                    }

                    AddBookEffect.ShowNotAddable -> {
                        scope.launch {
                            snackbar.show(
                                text = getString(Res.string.add_book_not_addable),
                                actionLabel = getString(Res.string.add_book_add_by_hand),
                                // Empty on purpose: the hit's data may not be copied into a private book.
                                // The message outlives a tab change, so the tab is opened too.
                                onAction = {
                                    navigator.openTab(AppTab.ADD_BOOK)
                                    navigator.navigate(ManualBookKey())
                                },
                            )
                        }
                    }

                    is AddBookEffect.OpenManualBook -> {
                        navigator.navigate(ManualBookKey(title = effect.title, isbn = effect.isbn))
                    }

                    AddBookEffect.ShowScanComingSoon -> {
                        scope.launch { snackbar.show(getString(Res.string.add_book_scan_coming_soon)) }
                    }
                }
            },
        ) { state, onEvent -> AddBookScreen(state = state, onEvent = onEvent) }
    }
}

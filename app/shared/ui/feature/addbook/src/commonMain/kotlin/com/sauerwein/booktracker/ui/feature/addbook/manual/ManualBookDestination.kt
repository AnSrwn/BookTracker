package com.sauerwein.booktracker.ui.feature.addbook.manual

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.common.SnackbarController
import com.sauerwein.booktracker.ui.feature.addbook.resources.Res
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_added_message
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_try_again
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_add_another
import com.sauerwein.booktracker.ui.feature.addbook.resources.manual_book_save_failed
import com.sauerwein.booktracker.ui.navigation.AddBookKey
import com.sauerwein.booktracker.ui.navigation.AppTab
import com.sauerwein.booktracker.ui.navigation.BookDetailKey
import com.sauerwein.booktracker.ui.navigation.ManualBookKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton
import org.koin.core.parameter.parametersOf

@Singleton
internal class ManualBookDestination : ScreenDestination<ManualBookKey>(ManualBookKey::class) {
    @Composable
    override fun Content(
        key: ManualBookKey,
        navigator: Navigator,
    ) {
        val snackbar = koinInject<SnackbarController>()
        val scope = rememberCoroutineScope()

        ScreenHost(
            viewModel = koinViewModel<ManualBookViewModel> { parametersOf(key) },
            onEffect = { effect ->
                when (effect) {
                    is ManualBookEffect.OpenSavedBook -> {
                        scope.launch {
                            // Read before this screen leaves: that cancels the scope at its next suspension
                            val message = getString(Res.string.add_book_added_message, effect.title)
                            val addAnother = getString(Res.string.manual_book_add_another)

                            navigator.goBack()
                            navigator.navigate(BookDetailKey(effect.id.value))
                            snackbar.show(message, addAnother, onAction = { navigator.openTab(AppTab.ADD_BOOK, AddBookKey.fresh()) })
                        }
                    }

                    is ManualBookEffect.ShowSaveFailed -> {
                        scope.launch {
                            snackbar.show(
                                text = getString(Res.string.manual_book_save_failed),
                                actionLabel = getString(Res.string.add_book_try_again),
                                onAction = effect.retry,
                            )
                        }
                    }

                    ManualBookEffect.NavigateBack -> {
                        navigator.goBack()
                    }
                }
            },
        ) { state, onEvent -> ManualBookScreen(state = state, onEvent = onEvent) }
    }
}

package com.sauerwein.booktracker.ui.feature.addbook.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.common.SnackbarController
import com.sauerwein.booktracker.ui.feature.addbook.resources.Res
import com.sauerwein.booktracker.ui.feature.addbook.resources.add_book_search_pending
import com.sauerwein.booktracker.ui.navigation.AddBookKey
import com.sauerwein.booktracker.ui.navigation.ManualBookKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

/**
 * Orchestrates [AddBookScreen] for [AddBookKey]: gets [AddBookViewModel] from Koin, passes every
 * event to it, and turns its effects into navigation or a message for the global
 * [SnackbarController] (D53, D55). Koin collects it as a [ScreenDestination] (D48).
 */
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
            viewModel = koinViewModel<AddBookViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    is AddBookEffect.ShowSearchNotAvailable -> {
                        scope.launch { snackbar.show(getString(Res.string.add_book_search_pending, effect.query)) }
                    }

                    AddBookEffect.OpenManualBook -> {
                        navigator.navigate(ManualBookKey)
                    }
                }
            },
        ) { state, onEvent -> AddBookScreen(state = state, onEvent = onEvent) }
    }
}

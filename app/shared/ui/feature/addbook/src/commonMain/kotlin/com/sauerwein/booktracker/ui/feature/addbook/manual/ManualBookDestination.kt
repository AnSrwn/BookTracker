package com.sauerwein.booktracker.ui.feature.addbook.manual

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.navigation.ManualBookKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

/**
 * Orchestrates [ManualBookScreen] for [ManualBookKey]: gets [ManualBookViewModel] from Koin, passes every event to
 * it and turns its effects into navigation (D53). Koin collects it as a [ScreenDestination] (D48).
 */
@Singleton
internal class ManualBookDestination : ScreenDestination<ManualBookKey>(ManualBookKey::class) {
    @Composable
    override fun Content(
        key: ManualBookKey,
        navigator: Navigator,
    ) {
        ScreenHost(
            viewModel = koinViewModel<ManualBookViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    ManualBookEffect.NavigateBack -> navigator.goBack()
                }
            },
        ) { _, onEvent -> ManualBookScreen(onEvent = onEvent) }
    }
}

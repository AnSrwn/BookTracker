package com.sauerwein.booktracker.ui.feature.developer.developer

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.navigation.DeveloperKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

@Singleton
internal class DeveloperDestination : ScreenDestination<DeveloperKey>(DeveloperKey::class) {
    @Composable
    override fun Content(
        key: DeveloperKey,
        navigator: Navigator,
    ) {
        ScreenHost(
            viewModel = koinViewModel<DeveloperViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    DeveloperEffect.NavigateBack -> navigator.goBack()
                }
            },
        ) { state, onEvent -> DeveloperScreen(state = state, onEvent = onEvent) }
    }
}

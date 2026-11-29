package com.sauerwein.booktracker.ui.feature.account.about

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.navigation.AboutKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

/**
 * Orchestrates [AboutScreen] for [AboutKey]: gets [AboutViewModel] from Koin, passes every event to
 * it and turns its effects into navigation (D53). Koin collects it as a [ScreenDestination] (D48).
 */
@Singleton
internal class AboutDestination : ScreenDestination<AboutKey>(AboutKey::class) {
    @Composable
    override fun Content(
        key: AboutKey,
        navigator: Navigator,
    ) {
        ScreenHost(
            viewModel = koinViewModel<AboutViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    AboutEffect.NavigateBack -> navigator.goBack()
                }
            },
        ) { _, onEvent -> AboutScreen(onEvent = onEvent) }
    }
}

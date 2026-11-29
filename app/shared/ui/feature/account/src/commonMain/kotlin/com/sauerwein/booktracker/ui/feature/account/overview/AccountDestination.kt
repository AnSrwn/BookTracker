package com.sauerwein.booktracker.ui.feature.account.overview

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.navigation.AboutKey
import com.sauerwein.booktracker.ui.navigation.AccountKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

/**
 * Orchestrates [AccountScreen] for [AccountKey]: gets [AccountViewModel] from Koin, passes every event to
 * it and turns its effects into navigation (D53). Koin collects it as a [ScreenDestination] (D48).
 */
@Singleton
internal class AccountDestination : ScreenDestination<AccountKey>(AccountKey::class) {
    @Composable
    override fun Content(
        key: AccountKey,
        navigator: Navigator,
    ) {
        ScreenHost(
            viewModel = koinViewModel<AccountViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    AccountEffect.OpenAbout -> navigator.navigate(AboutKey)
                }
            },
        ) { _, onEvent -> AccountScreen(onEvent = onEvent) }
    }
}

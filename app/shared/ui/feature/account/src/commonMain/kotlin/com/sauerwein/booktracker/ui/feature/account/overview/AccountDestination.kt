package com.sauerwein.booktracker.ui.feature.account.overview

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.navigation.AboutKey
import com.sauerwein.booktracker.ui.navigation.AccountKey
import com.sauerwein.booktracker.ui.navigation.DeveloperKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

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
                    AccountEffect.OpenDeveloper -> navigator.navigate(DeveloperKey)
                }
            },
        ) { state, onEvent -> AccountScreen(state = state, onEvent = onEvent) }
    }
}

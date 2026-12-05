package com.sauerwein.booktracker.ui.feature.welcome.welcome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.common.ScreenHost
import com.sauerwein.booktracker.ui.common.SnackbarController
import com.sauerwein.booktracker.ui.feature.welcome.resources.Res
import com.sauerwein.booktracker.ui.feature.welcome.resources.welcome_confirm_email_hint
import com.sauerwein.booktracker.ui.feature.welcome.resources.welcome_sign_in_failed
import com.sauerwein.booktracker.ui.navigation.DeveloperKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import com.sauerwein.booktracker.ui.navigation.WelcomeKey
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Singleton

@Singleton
internal class WelcomeDestination : ScreenDestination<WelcomeKey>(WelcomeKey::class) {
    @Composable
    override fun Content(
        key: WelcomeKey,
        navigator: Navigator,
    ) {
        val snackbar = koinInject<SnackbarController>()
        val scope = rememberCoroutineScope()
        ScreenHost(
            viewModel = koinViewModel<WelcomeViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    WelcomeEffect.ShowSignInFailed -> {
                        scope.launch { snackbar.show(getString(Res.string.welcome_sign_in_failed)) }
                    }

                    WelcomeEffect.ShowConfirmEmailHint -> {
                        scope.launch { snackbar.show(getString(Res.string.welcome_confirm_email_hint)) }
                    }

                    WelcomeEffect.OpenDeveloper -> {
                        navigator.navigate(DeveloperKey)
                    }
                }
            },
        ) { state, onEvent -> WelcomeScreen(state = state, onEvent = onEvent) }
    }
}

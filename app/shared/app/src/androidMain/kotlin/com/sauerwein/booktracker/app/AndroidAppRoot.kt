package com.sauerwein.booktracker.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import com.sauerwein.booktracker.app.resources.Res
import com.sauerwein.booktracker.app.resources.tab_account
import com.sauerwein.booktracker.app.resources.tab_add_book
import com.sauerwein.booktracker.app.resources.tab_bookshelf
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.usecases.ObserveSessionUseCase
import com.sauerwein.booktracker.ui.common.GlobalSnackbarHost
import com.sauerwein.booktracker.ui.common.signin.SignInBrowserHost
import com.sauerwein.booktracker.ui.designsystem.component.IconSet
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.TabNavigationBar
import com.sauerwein.booktracker.ui.designsystem.component.TabNavigationItem
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.navigation.AppTab
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun AndroidAppRoot() {
    BookTrackerTheme {
        // Outside the crossfade, so it stays while the welcome screen gives way to the tabs
        SignInBrowserHost()

        val session by koinInject<ObserveSessionUseCase>()().collectAsState()

        val root =
            when (session) {
                SessionState.Loading -> Root.LOADING
                SessionState.SignedOut -> Root.WELCOME
                is SessionState.SignedIn -> Root.TABS
            }

        // Each sign-in builds the tabs anew, so no screen or state of the last user stays
        Crossfade(targetState = root) { current ->
            when (current) {
                // Reading the session takes a moment; the empty background avoids a flash of the welcome screen
                Root.LOADING -> ScreenScaffold {}

                Root.WELCOME -> WelcomeContent()

                Root.TABS -> Tabs()
            }
        }
    }
}

private enum class Root { LOADING, WELCOME, TABS }

@Composable
private fun Tabs() {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.BOOKSHELF) }
    // All tabs stay in composition, so a hidden tab keeps its ViewModels and state.
    // Without key(tab) the calls from this loop would share remembered state and ViewModel stores.
    val tabs = AppTab.entries.associateWith { tab -> key(tab) { rememberStackState(tab.rootKey, tab) } }
    val current = tabs.getValue(selectedTab)

    val tabRequests = koinInject<TabRequests>()
    LaunchedEffect(tabRequests) { tabRequests.requests.collect { selectedTab = it } }

    // Back on the root of another tab returns to the bookshelf, as Material navigation expects
    BackHandler(enabled = selectedTab != AppTab.BOOKSHELF && current.backStack.size == 1) {
        selectedTab = AppTab.BOOKSHELF
    }

    // The keyboard covers the navigation bar, and the scaffold puts the message bar right above
    // the bar. So the host lifts the message bar only by the part of the keyboard above the bar.
    var bottomBarHeight by remember { mutableIntStateOf(0) }

    ScreenScaffold(
        contentWindowInsets = WindowInsets(0),
        messageHost = {
            GlobalSnackbarHost(
                Modifier.windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets(bottom = bottomBarHeight))),
            )
        },
        bottomBar = {
            TabNavigationBar(Modifier.onSizeChanged { bottomBarHeight = it.height }) {
                AppTab.entries.forEach { tab ->
                    TabNavigationItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = tab.icon,
                        selectedIcon = tab.selectedIcon,
                        label = stringResource(tab.label),
                    )
                }
            }
        },
    ) { padding ->
        StackContent(current, Modifier.padding(padding).consumeWindowInsets(padding))
    }
}

private val AppTab.label
    get() =
        when (this) {
            AppTab.BOOKSHELF -> Res.string.tab_bookshelf
            AppTab.ADD_BOOK -> Res.string.tab_add_book
            AppTab.ACCOUNT -> Res.string.tab_account
        }

private val AppTab.icon
    get() =
        when (this) {
            AppTab.BOOKSHELF -> IconSet.Bookshelf
            AppTab.ADD_BOOK -> IconSet.AddBook
            AppTab.ACCOUNT -> IconSet.Account
        }

private val AppTab.selectedIcon
    get() =
        when (this) {
            AppTab.BOOKSHELF -> IconSet.BookshelfSelected
            AppTab.ADD_BOOK -> IconSet.AddBookSelected
            AppTab.ACCOUNT -> IconSet.AccountSelected
        }

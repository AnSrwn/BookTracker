package com.sauerwein.booktracker.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sauerwein.booktracker.ui.navigation.AppNavKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import com.sauerwein.booktracker.ui.navigation.appNavSavedStateConfiguration
import org.koin.compose.koinInject

class StackState internal constructor(
    val backStack: NavBackStack<NavKey>,
    val navigator: Navigator,
    internal val entries: List<NavEntry<NavKey>>,
)

/**
 * Keep the result in composition while the stack lives, also while another tab is shown: Navigation 3
 * clears the stack's ViewModels and saved state when its entries leave composition.
 */
@Composable
fun rememberStackState(rootKey: AppNavKey): StackState {
    val backStack = rememberNavBackStack(appNavSavedStateConfiguration, rootKey)
    val navigator = remember(backStack) { BackStackNavigator(backStack) }
    val destinations = koinInject<ScreenDestinations>().all
    val entries =
        rememberDecoratedNavEntries(
            backStack = backStack,
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
            entryProvider =
                entryProvider {
                    destinations.forEach { it.registerIn(this, navigator) }
                },
        )
    return StackState(backStack, navigator, entries)
}

@Composable
fun StackContent(
    state: StackState,
    modifier: Modifier = Modifier,
) {
    NavDisplay(
        entries = state.entries,
        modifier = modifier,
        onBack = state.navigator::goBack,
    )
}

private class BackStackNavigator(
    private val backStack: NavBackStack<NavKey>,
) : Navigator {
    override fun navigate(key: AppNavKey) {
        backStack.add(key)
    }

    override fun goBack() {
        // The root stays; leaving a tab is the job of the tab bar, leaving the welcome flow takes a sign-in
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}

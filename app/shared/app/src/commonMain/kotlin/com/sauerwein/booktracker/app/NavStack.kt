package com.sauerwein.booktracker.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.sauerwein.booktracker.ui.designsystem.component.LocalScreenTransition
import com.sauerwein.booktracker.ui.navigation.AppNavKey
import com.sauerwein.booktracker.ui.navigation.AppTab
import com.sauerwein.booktracker.ui.navigation.Navigator
import com.sauerwein.booktracker.ui.navigation.appNavSavedStateConfiguration
import kotlinx.coroutines.flow.filter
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
fun rememberStackState(
    rootKey: AppNavKey,
    tab: AppTab? = null,
): StackState {
    val backStack = rememberNavBackStack(appNavSavedStateConfiguration, rootKey)
    val tabRequests = koinInject<TabRequests>()
    val navigator = remember(backStack, tabRequests) { BackStackNavigator(backStack, tabRequests) }

    if (tab != null) {
        LaunchedEffect(backStack, tabRequests, tab) {
            tabRequests.pendingRoots.filter { tab in it }.collect {
                tabRequests.takePendingRoot(tab)?.let { root -> backStack.replaceAllWith(root) }
            }
        }
    }

    val destinations = koinInject<ScreenDestinations>().all
    val entries =
        rememberDecoratedNavEntries(
            backStack = backStack,
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                    remember { screenTransitionDecorator() },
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
        popTransitionSpec = backTransition(),
        onBack = state.navigator::goBack,
    )
}

// The design system does not know Navigation 3, so each screen gets its transition from here
private fun screenTransitionDecorator() =
    NavEntryDecorator<NavKey> { entry ->
        CompositionLocalProvider(LocalScreenTransition provides LocalNavAnimatedContentScope.current.transition) {
            entry.Content()
        }
    }

private class BackStackNavigator(
    private val backStack: NavBackStack<NavKey>,
    private val tabRequests: TabRequests,
) : Navigator {
    override fun navigate(key: AppNavKey) {
        backStack.add(key)
    }

    override fun goBack() {
        // The root stays; leaving a tab is the job of the tab bar, leaving the welcome flow takes a sign-in
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    override fun openTab(tab: AppTab) = tabRequests.open(tab)

    override fun openTab(
        tab: AppTab,
        root: AppNavKey,
    ) = tabRequests.open(tab, root)
}

// Adds first, so the stack is never empty
internal fun NavBackStack<NavKey>.replaceAllWith(root: AppNavKey) {
    add(root)
    repeat(size - 1) { removeAt(0) }
}

package com.sauerwein.booktracker.ui.common

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.sauerwein.booktracker.ui.navigation.AppNavKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import kotlin.reflect.KClass

/**
 * One screen in the navigation graph and its orchestrator (D51, D53): which [key][keyClass] shows
 * it, which ViewModel serves it, and how that ViewModel's effects turn into navigation or messages.
 *
 * Write one per screen as `@Singleton internal class XDestination : ScreenDestination<XKey>(XKey::class)`,
 * with `ScreenDestination` as the direct parent: Koin collects every such class for shared/app,
 * which registers them with [registerIn] (D48). There are no lists to maintain.
 *
 * In [Content], get the ViewModel with `koinViewModel()` (Navigation 3 scopes it to the entry) and
 * pass every screen event to it; see [ScreenHost].
 */
abstract class ScreenDestination<K : AppNavKey>(
    val keyClass: KClass<K>,
) {
    @Composable
    abstract fun Content(
        key: K,
        navigator: Navigator,
    )

    /** Adds this destination as an entry of a Navigation 3 `entryProvider`. */
    fun registerIn(
        scope: EntryProviderScope<NavKey>,
        navigator: Navigator,
    ) {
        scope.addEntryProvider(keyClass) { key -> Content(key, navigator) }
    }
}

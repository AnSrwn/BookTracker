package com.sauerwein.booktracker.ui.common

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.sauerwein.booktracker.ui.navigation.AppNavKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import kotlin.reflect.KClass

/** One screen in the navigation graph. Koin collects every subclass marked `@Singleton`; see `app/AGENTS.md`. */
abstract class ScreenDestination<K : AppNavKey>(
    val keyClass: KClass<K>,
) {
    @Composable
    abstract fun Content(
        key: K,
        navigator: Navigator,
    )

    fun registerIn(
        scope: EntryProviderScope<NavKey>,
        navigator: Navigator,
    ) {
        scope.addEntryProvider(keyClass) { key -> Content(key, navigator) }
    }
}

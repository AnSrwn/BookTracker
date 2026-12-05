package com.sauerwein.booktracker.data.config

import com.sauerwein.booktracker.data.platform.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Singleton

/** The backend the app talks to now. Only the dev app can change it, and it remembers the choice. */
@Singleton
class CurrentEnvironment(
    @Provided private val flavor: AppFlavor,
    @Provided private val settings: SettingsStore,
) {
    private val state = MutableStateFlow(initial())

    val flow: StateFlow<AppEnvironment> = state.asStateFlow()

    val value: AppEnvironment get() = state.value

    val canSwitch: Boolean get() = flavor == AppFlavor.DEV

    fun switchTo(environment: AppEnvironment) {
        check(canSwitch) { "Only the dev app can switch the server" }

        settings.write(KEY, environment.name)
        state.value = environment
    }

    private fun initial(): AppEnvironment {
        if (!canSwitch) return flavor.defaultEnvironment

        val stored = settings.read(KEY)

        return AppEnvironment.entries.firstOrNull { it.name == stored } ?: flavor.defaultEnvironment
    }

    private companion object {
        const val KEY = "environment"
    }
}

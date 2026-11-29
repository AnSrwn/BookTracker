package com.sauerwein.booktracker.app

import com.sauerwein.booktracker.ui.common.ScreenDestination
import org.koin.core.annotation.Singleton

/** Koin fills [all] with every `@Singleton` subclass of [ScreenDestination] from all modules. */
@Singleton
class ScreenDestinations(
    val all: List<ScreenDestination<*>>,
) {
    init {
        val duplicates = all.groupBy { it.keyClass }.filterValues { it.size > 1 }.keys
        require(duplicates.isEmpty()) { "More than one destination for ${duplicates.map { it.simpleName }}" }
    }
}

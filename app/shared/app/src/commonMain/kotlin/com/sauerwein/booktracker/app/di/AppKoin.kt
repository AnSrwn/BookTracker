package com.sauerwein.booktracker.app.di

import com.sauerwein.booktracker.data.config.AppFlavor
import org.koin.core.annotation.KoinApplication
import org.koin.plugin.module.dsl.startKoin

/** The Koin Compiler Plugin adds every `@Configuration` module it finds, so there is no module list. */
@KoinApplication
class BookTrackerKoinApp

/** Call once per process. [flavorId] is the build flavor, `dev` or `prod`. */
fun initKoin(flavorId: String) {
    startKoin<BookTrackerKoinApp> {
        koin.declare(AppFlavor.fromId(flavorId))
    }
}

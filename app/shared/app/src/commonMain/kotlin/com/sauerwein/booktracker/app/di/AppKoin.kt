package com.sauerwein.booktracker.app.di

import com.sauerwein.booktracker.core.app.models.AppVersion
import com.sauerwein.booktracker.data.config.AppFlavor
import com.sauerwein.booktracker.data.platform.LocalFiles
import com.sauerwein.booktracker.data.platform.PlatformServices
import com.sauerwein.booktracker.data.platform.SecureStore
import com.sauerwein.booktracker.data.platform.SettingsStore
import org.koin.core.annotation.KoinApplication
import org.koin.plugin.module.dsl.startKoin

/** The Koin Compiler Plugin adds every `@Configuration` module it finds, so there is no module list. */
@KoinApplication
class BookTrackerKoinApp

/**
 * Call once per process. [flavorId] is the build flavor, `dev` or `prod`. The platform builds
 * [platform] first, because its parts need the platform's own objects, such as Android's context.
 */
fun initKoin(
    flavorId: String,
    versionName: String,
    platform: PlatformServices,
) {
    startKoin<BookTrackerKoinApp> {
        koin.declare(AppFlavor.fromId(flavorId))
        koin.declare(AppVersion(versionName))
        koin.declare<SecureStore>(platform.secureStore)
        koin.declare<SettingsStore>(platform.settingsStore)
        koin.declare<LocalFiles>(platform.localFiles)
    }
}

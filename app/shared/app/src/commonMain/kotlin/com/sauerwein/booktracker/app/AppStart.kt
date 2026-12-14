package com.sauerwein.booktracker.app

import coil3.SingletonImageLoader
import com.sauerwein.booktracker.app.di.initKoin
import com.sauerwein.booktracker.data.cover.CoverImageLoader
import com.sauerwein.booktracker.data.platform.PlatformServices
import org.koin.mp.KoinPlatform

/** Call once per process. See [initKoin] for the parameters. */
internal fun startSharedApp(
    flavorId: String,
    versionName: String,
    platform: PlatformServices,
) {
    initKoin(flavorId, versionName, platform)

    val koin = KoinPlatform.getKoin()

    SingletonImageLoader.setSafe { context -> koin.get<CoverImageLoader>().create(context) }
    koin.get<BookRefreshTrigger>().start()
}

package com.sauerwein.booktracker.app

import android.content.Context
import com.sauerwein.booktracker.app.di.initKoin
import com.sauerwein.booktracker.data.platform.AndroidSecureStore
import com.sauerwein.booktracker.data.platform.AndroidSettingsStore
import com.sauerwein.booktracker.data.platform.PlatformServices

/** Entry point for the Android app module, like [IosApp] for Swift. */
object AndroidApp {
    /** Call once from `Application.onCreate`. */
    fun start(
        context: Context,
        flavorId: String,
        versionName: String,
    ) {
        val appContext = context.applicationContext

        initKoin(
            flavorId = flavorId,
            versionName = versionName,
            platform = PlatformServices(AndroidSecureStore(appContext), AndroidSettingsStore(appContext)),
        )
    }
}

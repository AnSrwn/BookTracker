package com.sauerwein.booktracker.app

import android.content.Context
import com.sauerwein.booktracker.data.platform.AndroidSecureStore
import com.sauerwein.booktracker.data.platform.AndroidSettingsStore
import com.sauerwein.booktracker.data.platform.PlatformServices
import com.sauerwein.booktracker.data.platform.androidLocalFiles
import org.koin.mp.KoinPlatform

/** Entry point for the Android app module, like [IosApp] for Swift. */
object AndroidApp {
    // Not in the activity: Android may rebuild it only when the user comes back
    private var isInBackground = true

    /** Call once from `Application.onCreate`. */
    fun start(
        context: Context,
        flavorId: String,
        versionName: String,
    ) {
        val appContext = context.applicationContext

        startSharedApp(
            flavorId = flavorId,
            versionName = versionName,
            platform =
                PlatformServices(
                    secureStore = AndroidSecureStore(appContext),
                    settingsStore = AndroidSettingsStore(appContext),
                    localFiles = androidLocalFiles(appContext),
                ),
        )
    }

    /** Call from `Activity.onStart`. */
    fun onStart() {
        if (!isInBackground) return
        isInBackground = false

        KoinPlatform.getKoin().get<BookRefreshTrigger>().onForeground()
    }

    /**
     * Call from `Activity.onStop`.
     *
     * @param isRebuilding The system only rebuilds the activity, e.g. after a rotation; the user never left.
     */
    fun onStop(isRebuilding: Boolean) {
        if (!isRebuilding) isInBackground = true
    }
}

package com.sauerwein.booktracker.app

import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import com.sauerwein.booktracker.app.di.initKoin
import com.sauerwein.booktracker.data.platform.AndroidAuthBrowser
import com.sauerwein.booktracker.data.platform.AndroidSecureStore
import com.sauerwein.booktracker.data.platform.AndroidSettingsStore
import com.sauerwein.booktracker.data.platform.PlatformServices

/** Entry point for the Android app module, like [IosApp] for Swift. */
object AndroidApp {
    // The browser needs the activity to show the sign-in page, so the activity reaches it from here
    private lateinit var authBrowser: AndroidAuthBrowser

    /** Call once from `Application.onCreate`. */
    fun start(
        context: Context,
        flavorId: String,
        versionName: String,
    ) {
        val appContext = context.applicationContext
        authBrowser = AndroidAuthBrowser(appContext)

        initKoin(
            flavorId = flavorId,
            versionName = versionName,
            platform = PlatformServices(AndroidSecureStore(appContext), AndroidSettingsStore(appContext), authBrowser),
        )
    }

    /** Call in `onCreate` of the activity that shows the app, before it starts. */
    fun onActivityCreated(activity: ComponentActivity) = authBrowser.attach(activity)

    fun onActivityResumed() = authBrowser.onResumed()

    fun onActivityDestroyed(activity: ComponentActivity) = authBrowser.detach(activity)

    /** The redirect activity got the sign-in result from a browser without Auth Tab. */
    fun onAuthRedirect(uri: Uri) = authBrowser.onRedirect(uri)
}

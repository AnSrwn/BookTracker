package com.sauerwein.booktracker.android

import android.app.Application
import com.sauerwein.booktracker.app.AndroidApp

class BookTrackerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidApp.start(this, flavorId = BuildConfig.FLAVOR, versionName = BuildConfig.VERSION_NAME)
    }
}

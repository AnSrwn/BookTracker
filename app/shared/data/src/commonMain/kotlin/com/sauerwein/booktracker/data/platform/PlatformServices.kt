package com.sauerwein.booktracker.data.platform

/** What each platform builds before Koin starts; `initKoin` declares every part. */
class PlatformServices(
    val secureStore: SecureStore,
    val settingsStore: SettingsStore,
    val authBrowser: AuthBrowser,
)

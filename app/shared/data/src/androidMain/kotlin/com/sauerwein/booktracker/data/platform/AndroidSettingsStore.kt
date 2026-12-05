package com.sauerwein.booktracker.data.platform

import android.content.Context

class AndroidSettingsStore(
    context: Context,
) : SettingsStore {
    private val prefs = context.getSharedPreferences("booktracker_settings", Context.MODE_PRIVATE)

    override fun read(key: String): String? = prefs.getString(key, null)

    override fun write(
        key: String,
        value: String,
    ) {
        prefs.edit().putString(key, value).apply()
    }
}

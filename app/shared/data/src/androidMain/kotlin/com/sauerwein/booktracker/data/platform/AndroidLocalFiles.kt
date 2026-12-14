package com.sauerwein.booktracker.data.platform

import android.content.Context

fun androidLocalFiles(context: Context): LocalFiles =
    LocalFiles(
        databasePath = context.getDatabasePath("booktracker.db").absolutePath,
        coverCachePath = context.cacheDir.resolve("covers").absolutePath,
    )

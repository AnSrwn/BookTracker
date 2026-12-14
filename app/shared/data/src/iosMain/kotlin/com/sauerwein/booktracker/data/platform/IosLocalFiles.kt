package com.sauerwein.booktracker.data.platform

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

fun iosLocalFiles(): LocalFiles =
    LocalFiles(
        databasePath = databaseFolder().requirePath() + "/booktracker.db",
        coverCachePath = systemFolder(NSCachesDirectory).requirePath() + "/covers",
    )

// Out of backups, as on Android: the books belong to the session on this device. The flag sits on
// a folder of its own, because SQLite keeps more files next to the database.
@OptIn(ExperimentalForeignApi::class)
private fun databaseFolder(): NSURL? {
    val folder = systemFolder(NSApplicationSupportDirectory)?.URLByAppendingPathComponent("database", isDirectory = true)

    if (folder != null) {
        NSFileManager.defaultManager.createDirectoryAtURL(
            url = folder,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
        folder.setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    }

    return folder
}

// iOS does not create the Application Support folder itself
@OptIn(ExperimentalForeignApi::class)
private fun systemFolder(directory: NSSearchPathDirectory): NSURL? =
    NSFileManager.defaultManager.URLForDirectory(
        directory = directory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )

private fun NSURL?.requirePath(): String = checkNotNull(this?.path) { "No folder for the app's files" }

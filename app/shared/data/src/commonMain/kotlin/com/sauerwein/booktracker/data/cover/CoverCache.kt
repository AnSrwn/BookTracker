package com.sauerwein.booktracker.data.cover

import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import com.sauerwein.booktracker.data.platform.LocalFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import okio.Path.Companion.toPath
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Singleton

/** Covers show which books someone has, so they are cleared with the rest of the user's data. */
@Singleton
internal class CoverCache(
    @Provided private val files: LocalFiles,
) {
    val memory: MemoryCache by lazy { MemoryCache.Builder().maxSizeBytes(MEMORY_BYTES).build() }

    val disk: DiskCache by lazy {
        DiskCache
            .Builder()
            .directory(files.coverCachePath.toPath())
            .maxSizeBytes(DISK_BYTES)
            .build()
    }

    suspend fun clear() {
        withContext(Dispatchers.IO) {
            memory.clear()
            disk.clear()
        }
    }

    private companion object {
        const val MEMORY_BYTES = 32L * 1024 * 1024
        const val DISK_BYTES = 100L * 1024 * 1024
    }
}

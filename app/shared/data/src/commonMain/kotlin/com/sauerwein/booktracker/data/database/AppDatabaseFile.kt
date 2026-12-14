package com.sauerwein.booktracker.data.database

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.sauerwein.booktracker.data.book.BookDao
import com.sauerwein.booktracker.data.book.BookDaoProvider
import com.sauerwein.booktracker.data.platform.LocalFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path.Companion.toPath
import okio.SYSTEM
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Singleton

@Singleton
internal class AppDatabaseFile(
    @Provided private val files: LocalFiles,
) : BookDaoProvider {
    private var database = open()

    private val mutableDao = MutableStateFlow(database.bookDao())

    override val dao: StateFlow<BookDao> = mutableDao.asStateFlow()

    override suspend fun recreate() {
        withContext(Dispatchers.IO) {
            database.close()

            try {
                FILE_SUFFIXES.forEach { FileSystem.SYSTEM.delete((files.databasePath + it).toPath()) }
            } finally {
                // Also if a file could not be deleted: the closed database is of no use to anyone
                database = open()
                mutableDao.value = database.bookDao()
            }
        }
    }

    /** The database only copies what the backend has, so after a schema change it starts empty (ADR-004). */
    private fun open(): AppDatabase =
        appDatabaseBuilder(files.databasePath)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    private companion object {
        // SQLite keeps recent changes in files next to the database
        val FILE_SUFFIXES = listOf("", "-wal", "-shm")
    }
}

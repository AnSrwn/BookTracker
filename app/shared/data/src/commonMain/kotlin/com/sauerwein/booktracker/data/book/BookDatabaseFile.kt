package com.sauerwein.booktracker.data.book

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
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

/** Gives access to the book tables. The [dao] changes when the database is replaced, so do not keep it. */
internal interface BookDaoProvider {
    val dao: StateFlow<BookDao>

    /** Deletes the database, also a damaged one, and starts with an empty one. */
    suspend fun recreate()
}

@Singleton
internal class BookDatabaseFile(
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
    private fun open(): BookDatabase =
        bookDatabaseBuilder(files.databasePath)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    private companion object {
        // SQLite keeps recent changes in files next to the database
        val FILE_SUFFIXES = listOf("", "-wal", "-shm")
    }
}

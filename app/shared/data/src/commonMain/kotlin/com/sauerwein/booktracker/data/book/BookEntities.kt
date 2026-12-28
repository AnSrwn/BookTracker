package com.sauerwein.booktracker.data.book

import androidx.room3.ColumnTypeConverter
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Relation
import kotlinx.serialization.json.Json

/** The only shelf so far. A user with several shelves gets more rows. */
internal const val SHELF_ID = 0

@Entity(tableName = "book")
internal data class BookEntity(
    @PrimaryKey val id: String,
    val shelfId: Int = SHELF_ID,
    /**
     * Place in the backend's answer, newest added first. The answer holds no date for it. A book added
     * on this device goes before all others until the next refresh numbers them again.
     */
    val position: Int,
    val kind: String,
    val title: String,
    val authors: List<String>,
    val publisher: String?,
    val publicationYear: Int?,
    val pageCount: Int?,
    val language: String?,
    val isbn: String?,
    val coverUrl: String?,
)

@Entity(tableName = "shelf")
internal data class ShelfEntity(
    @PrimaryKey val id: Int = SHELF_ID,
    val isLoaded: Boolean = false,
    /** Null for the default order. */
    val sortOrder: String? = null,
)

/** Read in one query, so "loaded" never shows up before the books do. */
internal data class ShelfWithBooks(
    @Embedded val shelf: ShelfEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["shelfId"])
    val books: List<BookEntity>,
)

internal class AuthorsConverter {
    @ColumnTypeConverter
    fun toJson(authors: List<String>): String = Json.encodeToString(authors)

    @ColumnTypeConverter
    fun fromJson(json: String): List<String> = Json.decodeFromString(json)
}

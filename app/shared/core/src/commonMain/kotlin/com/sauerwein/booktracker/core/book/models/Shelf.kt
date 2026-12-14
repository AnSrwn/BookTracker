package com.sauerwein.booktracker.core.book.models

/** The user's books as stored on the device. */
data class Shelf(
    /** Newest added first, whatever [sortOrder] says. */
    val books: List<Book> = emptyList(),
    /** False until the books were loaded once. Tells an empty shelf from an unknown one. */
    val isLoaded: Boolean = false,
    val sortOrder: SortOrder = SortOrder.RECENTLY_ADDED,
)

enum class SortOrder { RECENTLY_ADDED, TITLE, AUTHOR }

/** State of the last or current load of the whole shelf. */
enum class RefreshState { IDLE, RUNNING, FAILED }

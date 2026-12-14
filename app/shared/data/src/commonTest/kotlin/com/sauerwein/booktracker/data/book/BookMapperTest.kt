package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.book.models.SortOrder
import kotlin.test.Test
import kotlin.test.assertEquals

class BookMapperTest {
    @Test
    fun privateBooksAreRecognized() {
        assertEquals(BookKind.PRIVATE, BookDto("b1", "PRIVATE", "Recipes").toEntity(position = 0).toBook().kind)
    }

    @Test
    fun anUnknownKindCountsAsCatalog() {
        assertEquals(BookKind.CATALOG, BookDto("b1", "SHARED", "Recipes").toEntity(position = 0).toBook().kind)
    }

    @Test
    fun theShelfHasItsBooksInTheOrderOfTheBackend() {
        val shelf = ShelfWithBooks(ShelfEntity(isLoaded = true), listOf(entity("b", position = 1), entity("a", position = 0))).toShelf()

        assertEquals(listOf("a", "b"), shelf.books.map { it.id.value })
    }

    @Test
    fun anUnknownSortOrderIsTheDefault() {
        assertEquals(SortOrder.AUTHOR, ShelfWithBooks(ShelfEntity(sortOrder = "AUTHOR"), emptyList()).toShelf().sortOrder)
        assertEquals(SortOrder.RECENTLY_ADDED, ShelfWithBooks(ShelfEntity(sortOrder = "PAGES"), emptyList()).toShelf().sortOrder)
    }

    @Test
    fun authorsSurviveTheDatabase() {
        val authors = listOf("Terry Pratchett", "Neil \"N\" Gaiman, Jr.")

        assertEquals(authors, AuthorsConverter().run { fromJson(toJson(authors)) })
    }
}

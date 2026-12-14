package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder
import kotlin.test.Test
import kotlin.test.assertEquals

class ArrangeBooksUseCaseTest {
    private val arrangeBooks = ArrangeBooksUseCase()

    private fun book(
        title: String,
        vararg authors: String,
        id: String = title,
    ) = Book(BookId(id), BookKind.CATALOG, title, authors.toList())

    private fun titles(
        books: List<Book>,
        query: String = "",
        order: SortOrder = SortOrder.RECENTLY_ADDED,
    ) = arrangeBooks(Shelf(books, isLoaded = true, sortOrder = order), query).map { it.title }

    private val library =
        listOf(
            book("Momo", "Michael Ende"),
            book("Über Menschen", "Juli Zeh"),
            book("Family recipes"),
            book("Good Omens", "Terry Pratchett", "Neil Gaiman"),
            book("Ärger im Paradies", "Amélie Nothomb"),
        )

    @Test
    fun recentlyAddedKeepsTheOrderOfTheShelf() {
        assertEquals(library.map { it.title }, titles(library))
    }

    @Test
    fun titlesSortWithUmlautsLikeTheirBaseLetter() {
        assertEquals(
            listOf("Ärger im Paradies", "Family recipes", "Good Omens", "Momo", "Über Menschen"),
            titles(library, order = SortOrder.TITLE),
        )
    }

    @Test
    fun titlesSortWithoutRegardToCase() {
        assertEquals(listOf("apple", "Banana"), titles(listOf(book("Banana"), book("apple")), order = SortOrder.TITLE))
    }

    @Test
    fun authorsSortByTheFirstNameAsWrittenAndNoAuthorComesLast() {
        assertEquals(
            listOf("Ärger im Paradies", "Über Menschen", "Momo", "Good Omens", "Family recipes"),
            titles(library, order = SortOrder.AUTHOR),
        )
    }

    @Test
    fun booksOfOneAuthorStayNewestFirst() {
        val books = listOf(book("Newer", "Juli Zeh"), book("Other", "Anna Seghers"), book("Older", "Juli Zeh"))

        assertEquals(listOf("Other", "Newer", "Older"), titles(books, order = SortOrder.AUTHOR))
    }

    @Test
    fun aBlankSearchKeepsAllBooks() {
        assertEquals(library.size, titles(library, query = "  ").size)
    }

    @Test
    fun theSearchFindsPartsOfTitlesAndOfAllAuthors() {
        assertEquals(listOf("Momo"), titles(library, query = "mom"))
        assertEquals(listOf("Good Omens"), titles(library, query = "gaim"))
    }

    @Test
    fun theSearchIgnoresCaseAndAccents() {
        assertEquals(listOf("Über Menschen"), titles(library, query = "UBER"))
        assertEquals(listOf("Ärger im Paradies"), titles(library, query = "amelie"))
        assertEquals(listOf("Über Menschen"), titles(library, query = "über"))
    }

    @Test
    fun anAccentTypedAsASeparateCharacterMatchesToo() {
        assertEquals(listOf("Über Menschen"), titles(library, query = "Über"))
    }

    @Test
    fun theSearchFindsUmlautsAlsoWrittenOut() {
        val books = listOf(book("Der Bär", "Herta Müller"), book("Other"))

        listOf("bär", "bar", "baer", "BAER", "müller", "muller", "mueller", "baer muller").forEach { query ->
            assertEquals(listOf("Der Bär"), titles(books, query), query)
        }
    }

    @Test
    fun anUmlautFindsTheWrittenOutSpelling() {
        val books = listOf(book("Poems", "Karl Ernst von Baer"), book("Other"))

        assertEquals(listOf("Poems"), titles(books, query = "bär"))
        assertEquals(listOf("Poems"), titles(books, query = "ba\u0308r"))
    }

    @Test
    fun everyWordMustMatchInAnyOrder() {
        assertEquals(listOf("Momo"), titles(library, query = "ende momo"))
        assertEquals(emptyList(), titles(library, query = "momo zeh"))
    }

    @Test
    fun aWordNeverMatchesAcrossTitleAndAuthor() {
        assertEquals(emptyList(), titles(listOf(book("Momo", "Ende")), query = "momoende"))
    }

    @Test
    fun matchesComeInTheChosenOrder() {
        assertEquals(listOf("Good Omens", "Momo", "Über Menschen"), titles(library, query = "en", order = SortOrder.TITLE))
    }
}

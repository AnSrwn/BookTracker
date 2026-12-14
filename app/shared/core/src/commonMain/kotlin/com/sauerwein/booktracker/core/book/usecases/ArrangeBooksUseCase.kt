package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.foldForComparison
import com.sauerwein.booktracker.core.book.foldWithUmlautsWrittenOut
import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder
import org.koin.core.annotation.Factory

/** Puts the books of a shelf in its sort order and keeps those that match a search. */
@Factory
class ArrangeBooksUseCase {
    operator fun invoke(
        shelf: Shelf,
        query: String,
    ): List<Book> = shelf.books.matching(query).sortedFor(shelf.sortOrder)

    private fun List<Book>.matching(query: String): List<Book> {
        val words = query.split(WHITESPACE).filter { it.isNotEmpty() }.map(::SearchText)
        if (words.isEmpty()) return this

        return filter { book ->
            val text = SearchText((listOf(book.title) + book.authors).joinToString("\n"))
            words.all { it in text }
        }
    }

    // Sorting is stable, so equal titles or authors stay in the order of the shelf: newest first
    private fun List<Book>.sortedFor(order: SortOrder): List<Book> =
        when (order) {
            SortOrder.RECENTLY_ADDED -> this
            SortOrder.TITLE -> sortedByText { it.title }
            SortOrder.AUTHOR -> sortedByText { it.authors.firstOrNull() }
        }

    /** Folds each text once, not for every comparison. Books without a text go to the end. */
    private fun List<Book>.sortedByText(text: (Book) -> String?): List<Book> =
        map { book -> text(book)?.foldForComparison() to book }
            .sortedWith(compareBy(nullsLast()) { (folded, _) -> folded })
            .map { (_, book) -> book }

    /** "Bär" is found as "bar" and as "baer", and finds both. */
    private class SearchText(
        text: String,
    ) {
        private val plain = text.foldForComparison()
        private val writtenOut = text.foldWithUmlautsWrittenOut()

        operator fun contains(part: SearchText): Boolean = part.plain in plain || part.writtenOut in writtenOut
    }

    private companion object {
        val WHITESPACE = Regex("\\s+")
    }
}

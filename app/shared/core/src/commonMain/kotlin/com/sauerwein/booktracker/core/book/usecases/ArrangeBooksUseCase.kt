package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.Book
import com.sauerwein.booktracker.core.book.Shelf
import com.sauerwein.booktracker.core.book.SortOrder
import com.sauerwein.booktracker.core.book.foldForComparison
import org.koin.core.annotation.Factory

/** Puts the books of a shelf in its sort order and keeps those that match a search. */
@Factory
class ArrangeBooksUseCase {
    operator fun invoke(
        shelf: Shelf,
        query: String,
    ): List<Book> = shelf.books.matching(query).sortedFor(shelf.sortOrder)

    private fun List<Book>.matching(query: String): List<Book> {
        val words = query.foldForComparison().split(WHITESPACE).filter { it.isNotEmpty() }
        if (words.isEmpty()) return this

        return filter { book ->
            val text = (listOf(book.title) + book.authors).joinToString("\n").foldForComparison()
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

    private companion object {
        val WHITESPACE = Regex("\\s+")
    }
}

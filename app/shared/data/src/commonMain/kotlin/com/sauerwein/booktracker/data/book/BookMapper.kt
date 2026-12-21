package com.sauerwein.booktracker.data.book

import com.sauerwein.booktracker.core.book.models.Book
import com.sauerwein.booktracker.core.book.models.BookId
import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.book.models.PrivateBookDraft
import com.sauerwein.booktracker.core.book.models.Shelf
import com.sauerwein.booktracker.core.book.models.SortOrder

internal fun BookDto.toEntity(position: Int) =
    BookEntity(
        id = id,
        position = position,
        kind = kind,
        title = title,
        authors = authors,
        publisher = publisher,
        publicationYear = publicationYear,
        pageCount = pageCount,
        language = language,
        isbn = isbn,
        coverUrl = coverUrl,
    )

internal fun BookEntity.toBook() =
    Book(
        id = BookId(id),
        // A kind this app version does not know is not the user's own book, so it gets no "Private" badge
        kind = BookKind.entries.firstOrNull { it.name == kind } ?: BookKind.CATALOG,
        title = title,
        authors = authors,
        publisher = publisher,
        publicationYear = publicationYear,
        pageCount = pageCount,
        language = language,
        isbn = isbn,
        coverUrl = coverUrl,
    )

internal fun ShelfWithBooks.toShelf() =
    Shelf(
        books = books.sortedBy { it.position }.map { it.toBook() },
        isLoaded = shelf.isLoaded,
        sortOrder = SortOrder.entries.firstOrNull { it.name == shelf.sortOrder } ?: SortOrder.RECENTLY_ADDED,
    )

internal fun PrivateBookDraft.toDto() =
    CreatePrivateBookDto(
        title = title,
        authors = authors.ifEmpty { null },
        publisher = publisher,
        isbn = isbn,
        publicationYear = publicationYear,
        pageCount = pageCount,
        language = language,
    )

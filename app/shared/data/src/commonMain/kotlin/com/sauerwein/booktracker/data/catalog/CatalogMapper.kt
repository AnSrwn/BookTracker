package com.sauerwein.booktracker.data.catalog

import com.sauerwein.booktracker.core.book.models.BookKind
import com.sauerwein.booktracker.core.catalog.models.CatalogHit

internal fun CatalogHitDto.toHit() =
    CatalogHit(
        // A hit without a kind can't be added, so its id is of no use
        id = id?.takeIf { kind != null },
        kind = BookKind.entries.firstOrNull { it.name == kind },
        title = title,
        authors = authors,
        publisher = publisher,
        isbn = isbn,
        publicationYear = publicationYear,
        pageCount = pageCount,
        coverUrl = coverUrl,
        language = language,
    )

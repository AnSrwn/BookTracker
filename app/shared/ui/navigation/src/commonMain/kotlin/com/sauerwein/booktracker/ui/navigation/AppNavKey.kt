package com.sauerwein.booktracker.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import kotlin.random.Random

/**
 * Keys are serializable so that back stacks survive process death. iOS has no reflection, so each
 * key is also registered in [appNavSavedStateConfiguration].
 */
@Serializable
sealed interface AppNavKey : NavKey

@Serializable
data object BookshelfKey : AppNavKey

@Serializable
data class BookDetailKey(
    val bookId: String,
) : AppNavKey

/** [query] is searched at once when it is not blank. */
@Serializable
data class AddBookKey(
    val query: String = "",
    val session: Long = 0,
) : AppNavKey {
    companion object {
        /**
         * A key no back stack holds yet, so the screen starts anew. Navigation 3 keeps the screen of an
         * equal key, which would show the last search instead of [query].
         */
        fun fresh(query: String = ""): AddBookKey = AddBookKey(query, session = Random.nextLong())
    }
}

/** For a book the catalog does not know. [title] and [isbn] fill the form at the start. */
@Serializable
data class ManualBookKey(
    val title: String = "",
    val isbn: String = "",
) : AppNavKey

@Serializable
data object AccountKey : AppNavKey

@Serializable
data object AboutKey : AppNavKey

@Serializable
data object WelcomeKey : AppNavKey

/** Dev builds only. */
@Serializable
data object DeveloperKey : AppNavKey

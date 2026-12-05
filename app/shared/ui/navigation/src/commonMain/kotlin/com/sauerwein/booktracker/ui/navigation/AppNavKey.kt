package com.sauerwein.booktracker.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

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

@Serializable
data object AddBookKey : AppNavKey

/** For a book the catalog does not know. */
@Serializable
data object ManualBookKey : AppNavKey

@Serializable
data object AccountKey : AppNavKey

@Serializable
data object AboutKey : AppNavKey

@Serializable
data object WelcomeKey : AppNavKey

/** Dev builds only. */
@Serializable
data object DeveloperKey : AppNavKey

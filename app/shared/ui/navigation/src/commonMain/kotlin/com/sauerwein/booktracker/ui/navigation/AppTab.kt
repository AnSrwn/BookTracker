package com.sauerwein.booktracker.ui.navigation

enum class AppTab(
    val rootKey: AppNavKey,
) {
    BOOKSHELF(BookshelfKey),
    ADD_BOOK(AddBookKey()),
    ACCOUNT(AccountKey),
}

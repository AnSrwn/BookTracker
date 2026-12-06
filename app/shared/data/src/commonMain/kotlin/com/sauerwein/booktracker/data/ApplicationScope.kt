package com.sauerwein.booktracker.data

import kotlinx.coroutines.CoroutineScope

/** Lives as long as the process: work that must finish even when the screen that started it is gone. */
class ApplicationScope(
    scope: CoroutineScope,
) : CoroutineScope by scope

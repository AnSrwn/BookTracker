package com.sauerwein.booktracker.ui.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.Singleton

/** One message in the queue. [id] tells two messages with the same text apart. */
data class SnackbarMessage(
    val id: Long,
    val text: String,
)

/**
 * The app-wide snackbar queue (D55, D57). A destination turns a message effect of its ViewModel
 * into text and calls [show]. [GlobalSnackbarHost] in the app shell shows [current] with
 * Material's snackbar, which reads it to screen readers and respects accessibility timeouts, and
 * calls [dismiss] when it is done. The queue lives here, so a message survives a screen or tab
 * change: on iOS the next visible tab shows the same message.
 */
@Singleton
class SnackbarController {
    private data class Queue(
        val nextId: Long = 0,
        val messages: List<SnackbarMessage> = emptyList(),
    )

    // Updated atomically, so show and dismiss are safe from any thread
    private val queue = MutableStateFlow(Queue())

    /** The message to show now, or null. */
    val current: Flow<SnackbarMessage?> = queue.map { it.messages.firstOrNull() }.distinctUntilChanged()

    fun show(text: String) {
        queue.update { it.copy(nextId = it.nextId + 1, messages = it.messages + SnackbarMessage(it.nextId, text)) }
    }

    /** Called by the host when [message] was shown; a stale call (another message is current) does nothing. */
    fun dismiss(message: SnackbarMessage) {
        queue.update { if (it.messages.firstOrNull() == message) it.copy(messages = it.messages.drop(1)) else it }
    }
}

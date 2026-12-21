package com.sauerwein.booktracker.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.sauerwein.booktracker.ui.designsystem.component.MessageBarHost
import com.sauerwein.booktracker.ui.designsystem.component.MessageBarResult
import com.sauerwein.booktracker.ui.designsystem.component.rememberMessageBarHostState
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject

/**
 * Place once per app shell: in the Android root scaffold and in each iOS tab root. A host that
 * stops while it shows a message leaves it in the queue, so the next visible host shows it again.
 */
@Composable
fun GlobalSnackbarHost(
    modifier: Modifier = Modifier,
    controller: SnackbarController = koinInject(),
) {
    val hostState = rememberMessageBarHostState()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(controller, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            controller.current.collectLatest { message ->
                if (message != null) {
                    val result = hostState.show(message.text, message.actionLabel)
                    controller.dismiss(message)

                    if (result == MessageBarResult.ACTION_PERFORMED) message.onAction()
                }
            }
        }
    }
    MessageBarHost(state = hostState, modifier = modifier)
}

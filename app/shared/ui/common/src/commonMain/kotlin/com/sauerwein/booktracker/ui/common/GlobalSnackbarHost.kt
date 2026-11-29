package com.sauerwein.booktracker.ui.common

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject

/**
 * Place once per app shell: in the Android root `Scaffold` and in each iOS tab root. A host that
 * stops while it shows a message leaves it in the queue, so the next visible host shows it again.
 */
@Composable
fun GlobalSnackbarHost(
    modifier: Modifier = Modifier,
    controller: SnackbarController = koinInject(),
) {
    val hostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(controller, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            controller.current.collectLatest { message ->
                if (message != null) {
                    hostState.showSnackbar(message.text, duration = SnackbarDuration.Short)
                    controller.dismiss(message)
                }
            }
        }
    }
    SnackbarHost(hostState = hostState, modifier = modifier)
}

package com.sauerwein.booktracker.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.common.GlobalSnackbarHost
import com.sauerwein.booktracker.ui.navigation.WelcomeKey

/** Has its own message host, since the tabs and their host are not there yet. */
@Composable
fun WelcomeContent() {
    Box(Modifier.fillMaxSize()) {
        StackContent(rememberStackState(WelcomeKey))
        GlobalSnackbarHost(Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing))
    }
}

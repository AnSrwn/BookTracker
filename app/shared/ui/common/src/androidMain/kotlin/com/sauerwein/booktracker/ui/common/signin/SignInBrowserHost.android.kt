package com.sauerwein.booktracker.ui.common.signin

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.browser.auth.AuthTabIntent
import androidx.browser.customtabs.CustomTabsClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.util.Consumer
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.koin.compose.koinInject

/**
 * Browsers without Auth Tab (older than Chrome 137) show a Custom Tab instead. Then the redirect
 * comes through the app's redirect activity, which hands it to the main activity as a new intent.
 */
@Composable
actual fun SignInBrowserHost() {
    val controller = koinInject<SignInController>()
    val context = LocalContext.current
    val activity = LocalActivity.current as? ComponentActivity ?: return
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val request by controller.request.collectAsState(null)
    val currentRequest by rememberUpdatedState(request)
    val cancel = remember(controller) { PendingCancel(controller) }

    // Registered under a saved key, so the result still arrives after the activity is recreated
    val launcher =
        rememberLauncherForActivityResult(AuthTabIntent.AuthenticateUserResultContract()) { result ->
            val uri = result.resultUri

            when {
                result.resultCode == AuthTabIntent.RESULT_OK && uri != null -> {
                    controller.onBrowserResult(BrowserResult.Redirect(uri.toString()))
                }

                // A Custom Tab also reports "cancelled" when it closes after a redirect, so wait for the redirect
                lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) -> {
                    cancel.post()
                }

                else -> {
                    cancel.whenResumed = true
                }
            }
        }

    DisposableEffect(lifecycle, cancel) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME && cancel.whenResumed) cancel.post() }
        lifecycle.addObserver(observer)

        onDispose { lifecycle.removeObserver(observer) }
    }

    // Only for the Custom Tab fallback: with an Auth Tab the redirect comes through the launcher, and the
    // redirect activity is exported, so another app could otherwise end the login with a fake redirect.
    // If Android destroys the activity while the tab is open, the login ends with it (ADR-005).
    DisposableEffect(activity, controller) {
        val listener =
            Consumer<Intent> { intent ->
                val uri = intent.data ?: return@Consumer
                val expected = uri.scheme == currentRequest?.redirectScheme

                if (expected && !authTabSupported(context)) controller.onBrowserResult(BrowserResult.Redirect(uri.toString()))
            }

        activity.addOnNewIntentListener(listener)

        onDispose { activity.removeOnNewIntentListener(listener) }
    }

    LaunchedEffect(request) {
        val current = request ?: return@LaunchedEffect
        if (!controller.claim(current)) return@LaunchedEffect

        cancel.whenResumed = false
        val intent = AuthTabIntent.Builder().setEphemeralBrowsingEnabled(ephemeralSupported(context)).build()
        try {
            intent.launch(launcher, Uri.parse(current.url), current.redirectScheme)
        } catch (_: ActivityNotFoundException) {
            controller.onBrowserResult(BrowserResult.Failed)
        }
    }
}

private class PendingCancel(
    private val controller: SignInController,
) {
    var whenResumed = false

    private val main = Handler(Looper.getMainLooper())

    fun post() {
        whenResumed = false
        // Posted, so a redirect that arrives in the same frame still wins over the cancel
        main.post { controller.onBrowserResult(BrowserResult.Cancelled) }
    }
}

private fun ephemeralSupported(context: Context): Boolean {
    val browser = CustomTabsClient.getPackageName(context, null) ?: return false

    return CustomTabsClient.isEphemeralBrowsingSupported(context, browser)
}

private fun authTabSupported(context: Context): Boolean {
    val browser = CustomTabsClient.getPackageName(context, null) ?: return false

    return CustomTabsClient.isAuthTabSupported(context, browser)
}

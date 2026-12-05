package com.sauerwein.booktracker.data.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.browser.auth.AuthTabIntent
import androidx.browser.customtabs.CustomTabsClient
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Opens Keycloak in an Auth Tab. Browsers without Auth Tab (older than Chrome 137) show a Custom Tab
 * instead; then the redirect comes in through the app's redirect activity, which calls [onRedirect].
 *
 * The activity calls [attach] in `onCreate`, [onResumed] in `onResume` and [detach] in `onDestroy`.
 */
class AndroidAuthBrowser(
    private val context: Context,
) : AuthBrowser {
    private var launcher: ActivityResultLauncher<android.content.Intent>? = null

    private var activity: ComponentActivity? = null

    private var pending: CompletableDeferred<BrowserResult>? = null

    private var cancelWhenResumed = false

    private val main = Handler(Looper.getMainLooper())

    override suspend fun open(
        url: String,
        redirectScheme: String,
    ): BrowserResult =
        withContext(Dispatchers.Main) {
            val launcher = launcher ?: return@withContext BrowserResult.Failed
            pending?.complete(BrowserResult.Cancelled)

            val result = CompletableDeferred<BrowserResult>()
            pending = result
            cancelWhenResumed = false

            val intent = AuthTabIntent.Builder().setEphemeralBrowsingEnabled(ephemeralSupported()).build()
            try {
                intent.launch(launcher, Uri.parse(url), redirectScheme)
            } catch (_: ActivityNotFoundException) {
                result.complete(BrowserResult.Failed)
            }

            result.await()
        }

    fun attach(activity: ComponentActivity) {
        this.activity = activity
        launcher = AuthTabIntent.registerActivityResultLauncher(activity, ::onAuthResult)
    }

    fun detach(activity: ComponentActivity) {
        if (this.activity !== activity) return
        this.activity = null
        launcher = null
    }

    /** The Custom Tab fallback delivered the redirect to the redirect activity. */
    fun onRedirect(uri: Uri) {
        pending?.complete(BrowserResult.Redirect(uri.toString()))
    }

    fun onResumed() {
        if (cancelWhenResumed) postCancel()
    }

    private fun onAuthResult(result: AuthTabIntent.AuthResult) {
        val uri = result.resultUri

        when {
            result.resultCode == AuthTabIntent.RESULT_OK && uri != null -> pending?.complete(BrowserResult.Redirect(uri.toString()))

            // A Custom Tab also reports "cancelled" when it closes after a redirect, so wait for the redirect
            activity?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) == true -> postCancel()

            else -> cancelWhenResumed = true
        }
    }

    private fun postCancel() {
        cancelWhenResumed = false
        // Posted, so a redirect that arrives in the same frame still wins over the cancel
        main.post { pending?.complete(BrowserResult.Cancelled) }
    }

    private fun ephemeralSupported(): Boolean {
        val browser = CustomTabsClient.getPackageName(context, null) ?: return false

        return CustomTabsClient.isEphemeralBrowsingSupported(context, browser)
    }
}

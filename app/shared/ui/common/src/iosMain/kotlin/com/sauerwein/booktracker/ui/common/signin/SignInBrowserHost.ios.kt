package com.sauerwein.booktracker.ui.common.signin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.compose.koinInject
import platform.AuthenticationServices.ASPresentationAnchor
import platform.AuthenticationServices.ASWebAuthenticationPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASWebAuthenticationSession
import platform.AuthenticationServices.ASWebAuthenticationSessionErrorCodeCanceledLogin
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.darwin.NSObject
import kotlin.coroutines.resume

@Composable
actual fun SignInBrowserHost() {
    val controller = koinInject<SignInController>()
    val request by controller.request.collectAsState(null)

    LaunchedEffect(request) {
        val current = request ?: return@LaunchedEffect
        if (!controller.claim(current)) return@LaunchedEffect

        try {
            controller.onBrowserResult(authenticate(current))
        } catch (e: CancellationException) {
            // This root left while the sheet was open; another root will not take the request over
            controller.onBrowserResult(BrowserResult.Cancelled)
            throw e
        }
    }
}

// Ephemeral, so Safari keeps no Keycloak cookie and every login asks for the password
private suspend fun authenticate(request: SignInRequest): BrowserResult {
    val target = NSURL.URLWithString(request.url) ?: return BrowserResult.Failed

    return suspendCancellableCoroutine { continuation ->
        val session =
            ASWebAuthenticationSession(uRL = target, callbackURLScheme = request.redirectScheme) { callback, error ->
                val result =
                    when {
                        callback?.absoluteString != null -> BrowserResult.Redirect(callback.absoluteString!!)
                        error?.code == ASWebAuthenticationSessionErrorCodeCanceledLogin -> BrowserResult.Cancelled
                        else -> BrowserResult.Failed
                    }

                if (continuation.isActive) continuation.resume(result)
            }

        session.presentationContextProvider = anchorProvider
        session.prefersEphemeralWebBrowserSession = true
        // Also keeps the session alive while the sheet is open; nothing else holds it
        continuation.invokeOnCancellation { session.cancel() }

        // The completion handler may already have reported the error
        if (!session.start() && continuation.isActive) continuation.resume(BrowserResult.Failed)
    }
}

// The session holds its anchor provider weakly, so one provider lives as long as the app
private val anchorProvider = WindowAnchorProvider()

private class WindowAnchorProvider :
    NSObject(),
    ASWebAuthenticationPresentationContextProvidingProtocol {
    override fun presentationAnchorForWebAuthenticationSession(session: ASWebAuthenticationSession): ASPresentationAnchor {
        val scenes =
            UIApplication.sharedApplication.connectedScenes
                .filterIsInstance<UIWindowScene>()
                .sortedByDescending { it.activationState == UISceneActivationStateForegroundActive }
        val windows = scenes.flatMap { scene -> scene.windows.filterIsInstance<UIWindow>() }

        // No key window while the root view controller is swapped; a window without a scene cannot show the sheet
        return windows.firstOrNull { it.isKeyWindow() }
            ?: windows.firstOrNull()
            ?: scenes.firstOrNull()?.let { UIWindow(windowScene = it) }
            ?: UIWindow()
    }
}

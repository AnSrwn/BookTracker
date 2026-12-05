package com.sauerwein.booktracker.data.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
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

// Ephemeral, so Safari keeps no Keycloak cookie and every login asks for the password
class IosAuthBrowser : AuthBrowser {
    // ASWebAuthenticationSession holds both weakly; the flow ends when they are released
    private var session: ASWebAuthenticationSession? = null

    private val anchorProvider = WindowAnchorProvider()

    override suspend fun open(
        url: String,
        redirectScheme: String,
    ): BrowserResult =
        withContext(Dispatchers.Main) {
            val target = NSURL.URLWithString(url) ?: return@withContext BrowserResult.Failed

            suspendCancellableCoroutine<BrowserResult> { continuation ->
                val authSession =
                    ASWebAuthenticationSession(uRL = target, callbackURLScheme = redirectScheme) { callback, error ->
                        session = null

                        val result =
                            when {
                                callback?.absoluteString != null -> BrowserResult.Redirect(callback.absoluteString!!)
                                error?.code == ASWebAuthenticationSessionErrorCodeCanceledLogin -> BrowserResult.Cancelled
                                else -> BrowserResult.Failed
                            }

                        if (continuation.isActive) continuation.resume(result)
                    }

                authSession.presentationContextProvider = anchorProvider
                authSession.prefersEphemeralWebBrowserSession = true
                session = authSession
                continuation.invokeOnCancellation { authSession.cancel() }

                if (!authSession.start()) {
                    session = null
                    continuation.resume(BrowserResult.Failed)
                }
            }
        }
}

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

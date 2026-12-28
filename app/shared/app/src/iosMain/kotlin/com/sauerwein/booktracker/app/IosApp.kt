package com.sauerwein.booktracker.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.usecases.ObserveSessionUseCase
import com.sauerwein.booktracker.data.platform.IosSecureStore
import com.sauerwein.booktracker.data.platform.IosSettingsStore
import com.sauerwein.booktracker.data.platform.PlatformServices
import com.sauerwein.booktracker.data.platform.iosLocalFiles
import com.sauerwein.booktracker.ui.common.GlobalSnackbarHost
import com.sauerwein.booktracker.ui.common.signin.SignInBrowserHost
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme
import com.sauerwein.booktracker.ui.navigation.AppTab
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform
import platform.UIKit.UIViewController

/** Entry point for Swift (`IosApp.shared`). The native tab bar holds one of its view controllers per tab. */
object IosApp {
    /** Call once from the AppDelegate. [versionName] is `CFBundleShortVersionString`. */
    fun start(
        flavorId: String,
        versionName: String,
    ) = startSharedApp(
        flavorId = flavorId,
        versionName = versionName,
        platform = PlatformServices(IosSecureStore(), IosSettingsStore(), iosLocalFiles()),
    )

    /**
     * Calls [onChange] on the main thread with true when someone signs in and false when no one is
     * signed in, first once the stored session is read. Swift shows the welcome flow or the tabs.
     */
    fun observeSignedIn(onChange: (Boolean) -> Unit): Subscription {
        val session = KoinPlatform.getKoin().get<ObserveSessionUseCase>()()

        val job =
            MainScope().launch {
                session
                    .filter { it != SessionState.Loading }
                    .map { it is SessionState.SignedIn }
                    .distinctUntilChanged()
                    .collect { onChange(it) }
            }

        return Subscription(job)
    }

    /** Call when the app comes back to the foreground. */
    fun onForeground() = KoinPlatform.getKoin().get<BookRefreshTrigger>().onForeground()

    /** Calls [onRequest] on the main thread with the position of the tab a screen wants to open. */
    fun observeTabRequests(onRequest: (Int) -> Unit): Subscription {
        val requests = KoinPlatform.getKoin().get<TabRequests>().requests

        return Subscription(MainScope().launch { requests.collect { onRequest(it.ordinal) } })
    }

    fun welcomeViewController(): UIViewController =
        ComposeUIViewController {
            BookTrackerTheme {
                WelcomeContent()
                SignInBrowserHost()
            }
        }

    fun bookshelfViewController(): UIViewController = tabViewController(AppTab.BOOKSHELF)

    fun addBookViewController(): UIViewController = tabViewController(AppTab.ADD_BOOK)

    fun accountViewController(): UIViewController = tabViewController(AppTab.ACCOUNT)

    private fun tabViewController(tab: AppTab): UIViewController =
        ComposeUIViewController {
            BookTrackerTheme {
                // Each tab is its own Compose root that stays alive, so its state lives as long as the tab
                Box(Modifier.fillMaxSize()) {
                    StackContent(rememberStackState(tab.rootKey, tab))
                    GlobalSnackbarHost(Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing))
                }
                SignInBrowserHost()
            }
        }
}

class Subscription internal constructor(
    private val job: Job,
) {
    fun cancel() = job.cancel()
}

package com.sauerwein.booktracker.ui.common.signin

import androidx.compose.runtime.Composable

/**
 * Shows the login page of [SignInController]: an Auth Tab on Android, an `ASWebAuthenticationSession`
 * on iOS. Place once per app shell root: the Android root and each iOS root.
 */
@Composable
expect fun SignInBrowserHost()

package com.sauerwein.booktracker.android

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.sauerwein.booktracker.app.AndroidApp

/**
 * Receives the sign-in redirect when the browser has no Auth Tab and shows a Custom Tab instead.
 * Any app can open this activity, so the sign-in code checks the `state` of every redirect.
 */
class AuthRedirectActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent.data?.let(AndroidApp::onAuthRedirect)

        // Closes the Custom Tab, which sits above the main activity in the same task
        val backToApp =
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(backToApp)

        finish()
    }
}

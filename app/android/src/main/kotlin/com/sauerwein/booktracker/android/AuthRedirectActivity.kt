package com.sauerwein.booktracker.android

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Receives the sign-in redirect when the browser has no Auth Tab and shows a Custom Tab instead.
 * Any app can open this activity, so the sign-in code checks the `state` of every redirect.
 */
class AuthRedirectActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Closes the Custom Tab, which sits above the main activity in the same task. The main
        // activity gets the redirect as a new intent and passes it to the login browser host.
        val backToApp =
            Intent(this, MainActivity::class.java)
                .setData(intent.data)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(backToApp)

        finish()
    }
}

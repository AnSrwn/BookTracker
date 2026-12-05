package com.sauerwein.booktracker.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sauerwein.booktracker.app.AndroidApp
import com.sauerwein.booktracker.app.AndroidAppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AndroidApp.onActivityCreated(this)
        setContent { AndroidAppRoot() }
    }

    override fun onResume() {
        super.onResume()
        AndroidApp.onActivityResumed()
    }

    override fun onDestroy() {
        AndroidApp.onActivityDestroyed(this)
        super.onDestroy()
    }
}

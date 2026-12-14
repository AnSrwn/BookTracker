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
        setContent { AndroidAppRoot() }
    }

    override fun onStart() {
        super.onStart()
        AndroidApp.onStart()
    }

    override fun onStop() {
        super.onStop()
        AndroidApp.onStop(isRebuilding = isChangingConfigurations)
    }
}

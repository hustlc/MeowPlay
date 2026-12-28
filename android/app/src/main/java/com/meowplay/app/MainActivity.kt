package com.meowplay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.meowplay.app.data.MeowAppState
import com.meowplay.app.ui.MeowPlayApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state = remember { MeowAppState(applicationContext) }
            MeowPlayApp(state)
        }
    }
}

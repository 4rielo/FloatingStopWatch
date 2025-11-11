package com.ascarafia.floatingstopwatch

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.ascarafia.floatingstopwatch.application.service.PlatformServiceStarterAndroid
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handleShortcutIntent(intent)
        setContent {
            App()
        }
    }


    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    private fun handleShortcutIntent(intent: Intent?) {
        val data = intent?.data?.toString() ?: return
        when (data) {
            "app://start_timer" -> {
                val config = StopwatchConfig.androidDefault()
                PlatformServiceStarterAndroid(this).startTimerService(StopwatchConfig.toJson(config))
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
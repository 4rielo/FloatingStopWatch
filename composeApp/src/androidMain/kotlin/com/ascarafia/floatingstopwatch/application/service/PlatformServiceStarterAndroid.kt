package com.ascarafia.floatingstopwatch.application.service

import android.content.Context
import android.content.Intent
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig
import com.ascarafia.floatingstopwatch.ui.presentation.bubbleService.BubbleServiceComposable

class PlatformServiceStarterAndroid(private val context: Context) : PlatformServiceStarter {
    override fun startTimerService(config: StopwatchConfig) {
        val intent = Intent(context, BubbleServiceComposable::class.java).apply {
            putExtra("CONFIG", config)
        }
        context.startForegroundService(intent)
    }
}
package com.ascarafia.floatingstopwatch

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ascarafia.floatingstopwatch.application.service.PlatformServiceStarterAndroid
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig

class ShortcutReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        println("************* ShortcutReceiver launched *************")
        when (intent.data?.toString()) {
            "app://start_timer" -> {
                println("************* start_timer launched *************")
                // Inicia el servicio directamente sin abrir actividad
                val config = StopwatchConfig.androidDefault()
                PlatformServiceStarterAndroid(context.applicationContext)
                    .startTimerService(StopwatchConfig.toJson(config))
            }
        }
    }
}

package com.ascarafia.floatingstopwatch.ui.presentation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.ascarafia.floatingstopwatch.application.service.PlatformServiceStarterAndroid
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig
import com.ascarafia.floatingstopwatch.ui.presentation.bubbleService.BubbleServiceComposable

class ShortcutHandlerActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Log para debug
        Log.d("ShortcutHandler", "onCreate - intent=${intent?.data}")

        val data = intent?.dataString
        if (data == "app://start_timer") {
            // Lanza el servicio sin mostrar UI
            val appCtx = applicationContext
            val configJson = StopwatchConfig.toJson(StopwatchConfig.androidDefault())
            // Usá ContextCompat para compatibilidad con versiones recientes
            PlatformServiceStarterAndroid(appCtx).startTimerService(configJson)

            Toast.makeText(appCtx, "Cronómetro iniciado", Toast.LENGTH_SHORT).show()
        }

        // Finalizamos inmediatamente para que no aparezca UI
        finish()
    }
}

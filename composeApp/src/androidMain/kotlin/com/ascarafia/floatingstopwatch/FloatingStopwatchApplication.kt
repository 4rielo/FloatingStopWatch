package com.ascarafia.floatingstopwatch

import android.app.Application
import com.ascarafia.floatingstopwatch.application.di.initKoin
import org.koin.android.ext.koin.androidContext

class FloatingStopwatchApplication: Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin (
            config = {
                androidContext(this@FloatingStopwatchApplication)
            }
        )
    }
}
package com.ascarafia.floatingstopwatch.ui.presentation.main_screen

import androidx.lifecycle.ViewModel
import com.ascarafia.floatingstopwatch.application.service.PlatformServiceStarter
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig

class MainViewModel(
    val platformServiceStarter: PlatformServiceStarter
): ViewModel() {
    fun launchService(serviceConfig: StopwatchConfig) {
        platformServiceStarter.startTimerService(serviceConfig)
    }
}
package com.ascarafia.floatingstopwatch.application.service

import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig

interface PlatformServiceStarter {
    fun startTimerService(config: StopwatchConfig)
}
package com.ascarafia.floatingstopwatch.ui.presentation.live_activity

interface LiveActivityManager {
    fun startLiveActivity(configJson: String)
    fun updateLiveActivity(configJson: String)
}
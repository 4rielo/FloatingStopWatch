package com.ascarafia.floatingstopwatch.application.service

import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig
import platform.Foundation.*
import platform.UserNotifications.*
//import platform.ActivityKit.*

class PlatformServiceStarterIos : PlatformServiceStarter {
    override fun startTimerService(config: StopwatchConfig) {
        // Lógica para lanzar Live Activity
        // Requiere integración con Swift code para usar ActivityKit (via Kotlin/Native interop)
//        startLiveActivityWithConfig(config)
    }
}
//
//@ObjCName("LiveActivityManager", exact = true)
//external class LiveActivityManager {
//    companion object {
//        fun startLiveActivity(configJson: String)
//    }
//}
package com.ascarafia.floatingstopwatch.application.service

import com.ascarafia.floatingstopwatch.ui.presentation.live_activity.LiveActivityManager

//import platform.ActivityKit.*

class PlatformServiceStarterIos(val liveActivityManager: LiveActivityManager) : PlatformServiceStarter {
    override fun startTimerService(config: String) {
        // Lógica para lanzar Live Activity
        // Requiere integración con Swift code para usar ActivityKit (via Kotlin/Native interop)
//        startLiveActivityWithConfig(config)

        liveActivityManager.startLiveActivity(config)
    }
}

//@OptIn(ExperimentalObjCName::class)
//@ObjCName("LiveActivityManager", exact = true)
//external class LiveActivityManager {
//    companion object {
//        fun startLiveActivity(configJson: String)
//    }
//}
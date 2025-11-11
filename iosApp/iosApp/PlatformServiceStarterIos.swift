//
// Created by Ariel Scarafia on 14/08/2025.
//

import Foundation
import ComposeApp

class PlatformServiceStarterIos: ComposeApp.PlatformServiceStarter {

    private let liveActivityManager: LiveActivityManager

    init(liveActivityManager: LiveActivityManager) {
        self.liveActivityManager = liveActivityManager
    }

    func startTimerService(config: String) {
        // Lógica para lanzar Live Activity
        // Requiere integración con Swift code para usar ActivityKit (via Kotlin/Native interop)
//        startLiveActivityWithConfig(config)

        liveActivityManager.startLiveActivity(configJson: config)
    }
}
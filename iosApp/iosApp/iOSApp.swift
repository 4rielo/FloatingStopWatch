import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    init() {
        let liveActivityManager = LiveActivityManagerImpl()
        InitKoinKt.doInitKoin(config: nil, liveActivityManager: liveActivityManager)
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
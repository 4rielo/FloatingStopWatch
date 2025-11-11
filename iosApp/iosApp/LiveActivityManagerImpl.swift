//
// Created by Ariel Scarafia on 03/08/2025.
//

import Foundation
import ActivityKit
import ComposeApp

final class LiveActivityManagerImpl: LiveActivityManager {
    func updateLiveActivity(configJson: String) {
        //TODO: update current liveActivity with new config
    }

    func startLiveActivity(configJson: String) {
        let liveActivityId = UUID(uuidString: AppConstants.timerActivityFixedUUIDString) ?? UUID()
        let timerAttributes = TimerAttributes.init(id: liveActivityId)

        print("*** Starting Live Activity with config: \(configJson)")

        guard let jsonData = configJson.data(using: .utf8) else {
            print("Error: No se pudo convertir el string JSON a Data.")
            return
        }

        let decoder = JSONDecoder()
        guard let contentState = try? decoder.decode(TimerAttributes.ContentState.self, from: jsonData) else {
            print("Error: No se parsear el JSON \(jsonData.description) a TimerAttributes.ContentState.")
            return
        }

        print("Launching Live Activity with state: \(contentState)")
        TimerStorage.shared.save(contentState)
        // Parse JSON, y luego iniciar Live Activity usando ActivityKit
        Task {
            await start()
        }
    }

    func start() async {
        guard ActivityAuthorizationInfo().areActivitiesEnabled else { return }

        let liveActivityId = UUID(uuidString: AppConstants.timerActivityFixedUUIDString) ?? UUID()
        let attrs = TimerAttributes(id: liveActivityId)
        let initialState = TimerStorage.shared.load()
        print("*** Live Activity (UUID: \(liveActivityId)) Initial state: \(initialState)")
        do {
            if let activity = Activity<TimerAttributes>.activities.first(where: { $0.attributes.id == liveActivityId }) {
                print("*** Live Activity (UUID: \(liveActivityId)) already exists")
                await activity.update(ActivityContent(state: initialState, staleDate: nil))
            } else {
                _ = try Activity.request(
                    attributes: attrs,
                    content: ActivityContent(state: initialState, staleDate: nil)
                )
            }
        } catch {
            print("Error al iniciar Live Activity: \(error)")
        }
    }
}

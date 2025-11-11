//
// Created by Ariel Scarafia on 14/08/2025.
//

import Foundation
import ActivityKit

final class TimerStorage {
    static let shared = TimerStorage()
    private let defaults = UserDefaults(suiteName: "org.ascarafia.floatingstopwatch.storage")!

    private let key = "liveTimerState"

    private var liveActivityTimer: Timer? = nil

    func save(_ state: TimerAttributes.ContentState) {
        if let data = try? JSONEncoder().encode(state) {
            defaults.set(data, forKey: key)
        }
    }

    func load() -> TimerAttributes.ContentState {
        if let data = defaults.data(forKey: key),
           let state = try? JSONDecoder().decode(TimerAttributes.ContentState.self, from: data) {
            return state
        }
        return TimerAttributes.ContentState(
            startDate: nil,
            elapsedBeforePause: 0,
            isPaused: true,
            sets: 0,
            hasSetCounter: false,
            hasRestAlarm: false,
            restTimeAlarm: 0,
            autoIncrementSetOnStart: false,
            autoIncrementSetOnReset: false
        )
    }
    
    func toggleTimer(for state: TimerAttributes.ContentState) {
        var state = state
        
        if state.isPaused {
            liveActivityTimer?.invalidate()
            liveActivityTimer = nil
        } else {
            liveActivityTimer = Timer(timeInterval: 1.0, repeats: true) { _ in
                state.elapsedBeforePause += 1
                self.updateLiveActivity(with: state)
                self.save(state)
            }
            
        }
    }
    
    private func updateLiveActivity(with state: TimerAttributes.ContentState) {
        let liveActivityId = UUID(uuidString: AppConstants.timerActivityFixedUUIDString) ?? UUID()
        
        let activity = Activity<TimerAttributes>.activities.first(where: { $0.attributes.id == liveActivityId })
        Task {
            await activity?.update(
                ActivityContent(state: state, staleDate: nil)
            )
        }
    }
}

//
// Created by Ariel Scarafia on 14/08/2025.
//
import AppIntents
import ActivityKit
import os


struct TestButtonIntent: LiveActivityIntent {
    static var title: LocalizedStringResource = "Test Button Intent"
    private let logger = Logger(subsystem: "com.ascarafia.DEBUG", category: "LiveActivity")

    // Necesitas un inicializador si el intent tiene parámetros,
    // pero este no los tiene, así que el init() por defecto está bien.
    // init() {} // No es necesario si no hay parámetros

    func perform() async throws -> some IntentResult {
        print("!!!!!!!!!!!!!! TEST BUTTON INTENT FIRED !!!!!!!!!!!!!!")
        logger.info("*****************************************👉 Test Button Intent FIRED desde LiveActivity")
        // Aquí no llames a updateState ni nada complejo, solo el print.
        return .result()
    }
}

struct ToggleTimerIntent: LiveActivityIntent {
    static var title: LocalizedStringResource = "Start / Pause Timer"

    func perform() async throws -> some IntentResult {
        updateState { state in
            if state.isPaused == true {
                state.isPaused = false
                state.startDate = Date()
            } else {
                if let start = state.startDate {
                    state.elapsedBeforePause += Date().timeIntervalSince(start)
                }
                state.startDate = nil
                state.isPaused = true
            }
        }
        return .result()
    }
}

struct ResetTimerIntent: LiveActivityIntent {
    static var title: LocalizedStringResource = "Reset Timer"

    func perform() async throws -> some IntentResult {
        updateState { state in
            state.isPaused = true
            state.startDate = nil
            state.elapsedBeforePause = 0
            state.sets = 0
        }
        return .result()
    }
}

struct IncrementSetsIntent: LiveActivityIntent {
    static var title: LocalizedStringResource = "Increase Sets"

    func perform() async throws -> some IntentResult {
        print("Will increment sets")

        updateState { state in
            state.sets += 1
        }
        return .result()
    }
}

struct DecrementSetsIntent: LiveActivityIntent {
    static var title: LocalizedStringResource = "Decrease Sets"

    func perform() async throws -> some IntentResult { 
        updateState { state in
            state.sets = max(0, state.sets - 1)
        }
        return .result()
    }
}

// Función helper que actualiza el estado y el Live Activity
private func updateState(_ mutate: (inout TimerAttributes.ContentState) -> Void) {
    let storage = TimerStorage.shared
    var state = storage.load()
    let previousState = storage.load()
    mutate(&state)
    storage.save(state)
    if state.isPaused != previousState.isPaused {
        storage.toggleTimer(for: state)
    }

    // Actualizar la Live Activity existente
    updateLiveActivity(with: state)
    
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

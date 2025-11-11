//
// Created by Ariel Scarafia on 14/08/2025.
//

import WidgetKit
import SwiftUI
import ActivityKit
import os

struct LiveActivityView: View {
    @State var state: TimerAttributes.ContentState
    
    var body: some View {
        VStack(spacing: 8) {
            HStack(spacing: 16) {
                Button(intent: ToggleTimerIntent()) {
                    Label(state.isPaused ? "Start" : "Pause",
                          systemImage: state.isPaused ? "play.fill" : "pause.fill")
                }
                
                TimelineView(.periodic(from: .now, by: 1.0)) { context in
                    
                    let elapsed = calcElapsed(since: state.startDate,
                                              pausedTime: state.elapsedBeforePause,
                                              isPaused: state.isPaused,
                                              now: context.date)
                    
                    Text(format(elapsed))
                        .font(.system(size: 36, weight: .bold, design: .rounded))
                        .monospacedDigit()
                }
                Button(intent: ResetTimerIntent()) {
                    Label("Reset", systemImage: "arrow.counterclockwise")
                }
            }

            if state.hasSetCounter {
                HStack(spacing: 16) {
                    Button(intent: DecrementSetsIntent()) {
                        Image(systemName: "minus.circle.fill")
                    }
                    Text("Sets: \(state.sets)")
                        .font(.headline)
                    Button(intent: IncrementSetsIntent()) {
                        Image(systemName: "plus.circle.fill")
                    }
                }
            }
        }
        .padding()
    }

    private func calcElapsed(since start: Date?,
                             pausedTime: TimeInterval,
                             isPaused: Bool,
                             now: Date) -> TimeInterval {
        if isPaused || start == nil { return pausedTime }
        return pausedTime + now.timeIntervalSince(start!)
        
    }

    private func format(_ t: TimeInterval) -> String {
        let ti = Int(t.rounded())
        let m = ti / 60
        let s = ti % 60
        return String(format: "%02d:%02d", m, s)
    }
}

//@main
//struct GymTimerWidget: Widget {
//    var body: some WidgetConfiguration {
//        ActivityConfiguration(for: TimerAttributes.self) { context in
//            LiveActivityView(state: context.state)
//        } dynamicIsland: { context in
//            DynamicIsland {
//                DynamicIslandExpandedRegion(.center) {
//                    LiveActivityView(state: context.state)
//                }
//            } compactLeading: {
//                Text("\(context.state.sets)")
//            } compactTrailing: {
//                Image(systemName: context.state.isPaused ? "pause.fill" : "play.fill")
//            } minimal: {
//                Image(systemName: "stopwatch.fill")
//            }
//        }
//    }
//}

//
//  floatingLiveActivityLiveActivity.swift
//  floatingLiveActivity
//
//  Created by Ariel Scarafia on 14/08/2025.
//

import ActivityKit
import WidgetKit
import SwiftUI

//struct floatingLiveActivityAttributes: ActivityAttributes {
//    public struct ContentState: Codable, Hashable {
//        // Dynamic stateful properties about your activity go here!
//        var emoji: String
//    }
//
//    // Fixed non-changing properties about your activity go here!
//    var name: String
//}

//struct floatingLiveActivityLiveActivity: Widget {
//    var body: some WidgetConfiguration {
//        ActivityConfiguration(for: floatingLiveActivityAttributes.self) { context in
//            // Lock screen/banner UI goes here
//            VStack {
//                Text("Hello \(context.state.emoji)")
//            }
//            .activityBackgroundTint(Color.cyan)
//            .activitySystemActionForegroundColor(Color.black)
//
//        } dynamicIsland: { context in
//            DynamicIsland {
//                // Expanded UI goes here.  Compose the expanded UI through
//                // various regions, like leading/trailing/center/bottom
//                DynamicIslandExpandedRegion(.leading) {
//                    Text("Leading")
//                }
//                DynamicIslandExpandedRegion(.trailing) {
//                    Text("Trailing")
//                }
//                DynamicIslandExpandedRegion(.bottom) {
//                    Text("Bottom \(context.state.emoji)")
//                    // more content
//                }
//            } compactLeading: {
//                Text("L")
//            } compactTrailing: {
//                Text("T \(context.state.emoji)")
//            } minimal: {
//                Text(context.state.emoji)
//            }
//            .widgetURL(URL(string: "http://www.apple.com"))
//            .keylineTint(Color.red)
//        }
//    }
//}

struct GymTimerWidget: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: TimerAttributes.self) { context in
            //LiveActivityView(state: context.state)
            VStack(spacing: 8) {
                HStack(spacing: 16) {
                    Button(intent: ToggleTimerIntent()) {
                        Label(context.state.isPaused ? "Start" : "Pause",
                              systemImage: context.state.isPaused ? "play.fill" : "pause.fill")
                    }
                    
                    if context.state.isPaused {
                        Text(format(context.state.elapsedBeforePause))
                            .font(.system(size: 36, weight: .bold, design: .rounded))
                            .monospacedDigit()
                    } else {
                        let startDate = Date(timeInterval: -(context.state.elapsedBeforePause), since: (context.state.startDate ?? .now))
                        let timeInterval = startDate...Date(timeInterval: 1000, since: .now)
                        Text(timerInterval: timeInterval, countsDown: false, showsHours: false)
                            .font(.system(size: 36, weight: .bold, design: .rounded))
                            .monospacedDigit()
                    }
                    
                    Button(intent: ResetTimerIntent()) {
                        Label("Reset", systemImage: "arrow.counterclockwise")
                    }
                }
                if context.state.hasSetCounter {
                    HStack(spacing: 16) {
                        Button(intent: DecrementSetsIntent()) {
                            Image(systemName: "minus.circle.fill")
                        }
                        Text("Sets: \(context.state.sets)")
                            .font(.headline)
                        Button(intent: IncrementSetsIntent()) {
                            Image(systemName: "plus.circle.fill")
                        }
                    }
                }
            }
            .padding()
        } dynamicIsland: { context in
            DynamicIsland {
                DynamicIslandExpandedRegion(.leading) {
                    GroupBox() {
                        Button(intent: ToggleTimerIntent()) {
                            Image(systemName: context.state.isPaused ? "play.fill" : "pause.fill")
                        }
                    }
                    .background(.clear)
                    .scaledToFill()
                }
                DynamicIslandExpandedRegion(.center) {
                    GroupBox() {
                        if context.state.isPaused {
                            Text(format(context.state.elapsedBeforePause))
                                .font(.system(size: 36, weight: .bold, design: .rounded))
                                .monospacedDigit()
                                .multilineTextAlignment(.center)
                                .frame(width: 120)
                        } else {
                            let startDate = Date(timeInterval: -(context.state.elapsedBeforePause), since: (context.state.startDate ?? .now))
                            let timeInterval = startDate...Date(timeInterval: 1000, since: .now)
                            Text(timerInterval: timeInterval, countsDown: false, showsHours: false)
                                .font(.system(size: 36, weight: .bold, design: .rounded))
                                .monospacedDigit()
                                .multilineTextAlignment(.center)
                                .frame(width: 120)
                        }
                    }
                    .frame(width: 100)
                    .padding()
                    //LiveActivityView(state: context.state)
                }
                DynamicIslandExpandedRegion(.trailing) {
                    GroupBox() {
                        Button(intent: ResetTimerIntent()) {
                            Image(systemName: "arrow.counterclockwise")
                        }
                    }
                    .background(.clear)
                    .scaledToFill()
                }
                DynamicIslandExpandedRegion(.bottom) {
                    if context.state.hasSetCounter {
                        HStack(spacing: 16) {
                            Button(intent: DecrementSetsIntent()) {
                                Image(systemName: "minus.circle.fill")
                            }
                            Text("Sets: \(context.state.sets)")
                                .font(.headline)
                            Button(intent: IncrementSetsIntent()) {
                                Image(systemName: "plus.circle.fill")
                            }
                        }
                    }
                }
            } compactLeading: {
                if context.state.isPaused {
                    Text(format(context.state.elapsedBeforePause))
                        .font(.system(size: 12, weight: .bold, design: .rounded))
                        .monospacedDigit()
                        .multilineTextAlignment(.trailing)
                        .frame(width: 30)
                } else {
                    let startDate = Date(timeInterval: -(context.state.elapsedBeforePause), since: (context.state.startDate ?? .now))
                    let timeInterval = startDate...Date(timeInterval: 1000, since: .now)
                    Text(timerInterval: timeInterval, countsDown: false, showsHours: false)
                        .font(.system(size: 12, weight: .bold, design: .rounded))
                        .monospacedDigit()
                        .multilineTextAlignment(.trailing)
                        .frame(width: 30)
                }
                //Text("\(context.state.sets)")
            } compactTrailing: {
                Image(systemName: "stopwatch.fill") //Im8age(systemName: context.state.isPaused == true ? "pause.fill" : "play.fill")
            } minimal: {
                Image(systemName: "stopwatch.fill")
            }
        }
    }
    
    private func format(_ t: TimeInterval) -> String {
        let ti = Int(t.rounded())
        let m = ti / 60
        let s = ti % 60
        return String(format: "%0d:%02d", m, s)
    }
}

//extension floatingLiveActivityAttributes {
//    fileprivate static var preview: floatingLiveActivityAttributes {
//        floatingLiveActivityAttributes(name: "World")
//    }
//}
//
//extension floatingLiveActivityAttributes.ContentState {
//    fileprivate static var smiley: floatingLiveActivityAttributes.ContentState {
//        floatingLiveActivityAttributes.ContentState(emoji: "😀")
//     }
//     
//     fileprivate static var starEyes: floatingLiveActivityAttributes.ContentState {
//         floatingLiveActivityAttributes.ContentState(emoji: "🤩")
//     }
//}
//
//#Preview("Notification", as: .content, using: floatingLiveActivityAttributes.preview) {
//    GymTimerWidget()
//} contentStates: {
//    floatingLiveActivityAttributes.ContentState.smiley
//    floatingLiveActivityAttributes.ContentState.starEyes
//}

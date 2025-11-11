//
// Created by Ariel Scarafia on 14/08/2025.
//

import Foundation
import ActivityKit

struct TimerAttributes: ActivityAttributes {
    public struct ContentState: Codable, Hashable {
        var startDate: Date?
        var elapsedBeforePause: TimeInterval = 0
        var isPaused: Bool = true
        var sets: Int = 0
        let hasSetCounter: Bool
        let hasRestAlarm: Bool
        let restTimeAlarm: Int
        let autoIncrementSetOnStart: Bool
        let autoIncrementSetOnReset: Bool

        enum CodingKeys: String, CodingKey {
            case startDate
            case elapsedBeforePause
            case isPaused
            case sets
            case hasSetCounter
            case hasRestAlarm
            case restTimeAlarm
            case autoIncrementSetOnStart
            case autoIncrementSetOnReset
        }

        init(
            startDate: Date? = nil,
            elapsedBeforePause: TimeInterval = 0,
            isPaused: Bool = true,
            sets: Int = 0,
            hasSetCounter: Bool,
            hasRestAlarm: Bool,
            restTimeAlarm: Int,
            autoIncrementSetOnStart: Bool,
            autoIncrementSetOnReset: Bool) {
                self.startDate = startDate
                self.elapsedBeforePause = elapsedBeforePause
                self.isPaused = isPaused
                self.sets = sets
                self.hasSetCounter = hasSetCounter
                self.hasRestAlarm = hasRestAlarm
                self.restTimeAlarm = restTimeAlarm
                self.autoIncrementSetOnStart = autoIncrementSetOnStart
                self.autoIncrementSetOnReset = autoIncrementSetOnReset
        }

        public init(from decoder: Decoder) throws {
            let container = try decoder.container(keyedBy: CodingKeys.self)

            self.startDate = try container.decodeIfPresent(Date.self, forKey: .startDate) ?? Date()
            self.elapsedBeforePause = (try container.decodeIfPresent(TimeInterval.self, forKey: .elapsedBeforePause)) ?? 0
            self.isPaused = (try container.decodeIfPresent(Bool.self, forKey: .isPaused)) ?? true
            self.sets = (try container.decodeIfPresent(Int.self, forKey: .sets)) ?? 0

            self.hasSetCounter = try container.decode(Bool.self, forKey: .hasSetCounter)
            self.hasRestAlarm = try container.decode(Bool.self, forKey: .hasRestAlarm)
            self.restTimeAlarm = try container.decode(Int.self, forKey: .restTimeAlarm)
            self.autoIncrementSetOnStart = try container.decode(Bool.self, forKey: .autoIncrementSetOnStart)
            self.autoIncrementSetOnReset = try container.decode(Bool.self, forKey: .autoIncrementSetOnReset)
        }

        public func encode(to encoder: Encoder) throws {
            var container = encoder.container(keyedBy: CodingKeys.self)
            try container.encodeIfPresent(self.startDate, forKey: .startDate)
            try container.encode(self.elapsedBeforePause, forKey: .elapsedBeforePause)
            try container.encode(self.isPaused, forKey: .isPaused)
            try container.encode(self.sets, forKey: .sets)
            try container.encode(self.hasSetCounter, forKey: .hasSetCounter)
            try container.encode(self.hasRestAlarm, forKey: .hasRestAlarm)
            try container.encode(self.restTimeAlarm, forKey: .restTimeAlarm)
            try container.encode(self.autoIncrementSetOnStart, forKey: .autoIncrementSetOnStart)
            try container.encode(self.autoIncrementSetOnReset, forKey: .autoIncrementSetOnReset)
        }
    }

    let id: UUID
}

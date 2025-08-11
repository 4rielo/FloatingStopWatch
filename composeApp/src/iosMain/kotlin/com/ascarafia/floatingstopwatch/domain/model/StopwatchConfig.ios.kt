package com.ascarafia.floatingstopwatch.domain.model

actual data class StopwatchConfig actual constructor(
    actual val hasSetCounter: Boolean,
    actual val hasRestAlarm: Boolean,
    actual val restTimeAlarm: Int,
    actual val autoIncrementSetOnStart: Boolean,
    actual val autoIncrementSetOnReset: Boolean
) {
    actual companion object {
        actual fun default(): StopwatchConfig {
            return StopwatchConfig(
                hasSetCounter = false,
                hasRestAlarm = false,
                restTimeAlarm = 0,
                autoIncrementSetOnStart = false,
                autoIncrementSetOnReset = false
            )
        }
    }
}
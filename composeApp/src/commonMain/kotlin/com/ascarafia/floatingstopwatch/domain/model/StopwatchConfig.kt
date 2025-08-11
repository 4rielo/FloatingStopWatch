package com.ascarafia.floatingstopwatch.domain.model
expect class StopwatchConfig(
    hasSetCounter: Boolean,
    hasRestAlarm: Boolean,
    restTimeAlarm: Int,
    autoIncrementSetOnStart: Boolean,
    autoIncrementSetOnReset: Boolean
) {
    val hasSetCounter: Boolean
    val hasRestAlarm: Boolean
    val restTimeAlarm: Int
    val autoIncrementSetOnStart: Boolean
    val autoIncrementSetOnReset: Boolean
    companion object {
        fun default(): StopwatchConfig
    }
}

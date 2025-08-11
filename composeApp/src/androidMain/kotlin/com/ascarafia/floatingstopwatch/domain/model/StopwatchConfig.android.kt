package com.ascarafia.floatingstopwatch.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
actual data class StopwatchConfig actual constructor(
    actual val hasSetCounter: Boolean,
    actual val hasRestAlarm: Boolean,
    actual val restTimeAlarm: Int,
    actual val autoIncrementSetOnStart: Boolean,
    actual val autoIncrementSetOnReset: Boolean
) : Parcelable {
    actual companion object {
        actual fun default(): StopwatchConfig {
            return StopwatchConfig(
                hasSetCounter = false,
                hasRestAlarm = false,
                restTimeAlarm = 60,
                autoIncrementSetOnStart = false,
                autoIncrementSetOnReset = false
            )
        }
    }
}
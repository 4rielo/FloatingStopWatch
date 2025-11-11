package com.ascarafia.floatingstopwatch.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class StopwatchConfig(
     val hasSetCounter: Boolean,
     val hasRestAlarm: Boolean,
     val restTimeAlarm: Int,
     val autoIncrementSetOnStart: Boolean,
     val autoIncrementSetOnReset: Boolean
)  {
     companion object {
         fun default(): StopwatchConfig {
             return StopwatchConfig(
                 hasSetCounter = false,
                 hasRestAlarm = false,
                 restTimeAlarm = 60,
                 autoIncrementSetOnStart = false,
                 autoIncrementSetOnReset = false
             )
         }

         fun androidDefault(): StopwatchConfig {
             return StopwatchConfig(
                 hasSetCounter = true,
                 hasRestAlarm = true,
                 restTimeAlarm = 60,
                 autoIncrementSetOnStart = false,
                 autoIncrementSetOnReset = false
             )
         }

         fun fromJson(jsonString: String?): StopwatchConfig {
            if (jsonString.isNullOrBlank()) {
                return default()
            }
            return try {
                Json.decodeFromString<StopwatchConfig>(jsonString) // [2]
            } catch (e: Exception) {
                default()
            }
        }

         fun toJson(config: StopwatchConfig): String {
            return Json.encodeToString(value = config)
        }
    }
}


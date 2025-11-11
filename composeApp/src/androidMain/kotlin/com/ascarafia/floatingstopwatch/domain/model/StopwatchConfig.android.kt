//package com.ascarafia.floatingstopwatch.domain.model
//
//import android.util.Log
//import kotlinx.serialization.Serializable
//import kotlinx.serialization.encodeToString
//import kotlinx.serialization.json.Json
//
//@Serializable
//actual data class StopwatchConfig actual constructor(
//    actual val hasSetCounter: Boolean,
//    actual val hasRestAlarm: Boolean,
//    actual val restTimeAlarm: Int,
//    actual val autoIncrementSetOnStart: Boolean,
//    actual val autoIncrementSetOnReset: Boolean
//)  {
//    actual companion object {
//        actual fun default(): StopwatchConfig {
//            return StopwatchConfig(
//                hasSetCounter = false,
//                hasRestAlarm = false,
//                restTimeAlarm = 60,
//                autoIncrementSetOnStart = false,
//                autoIncrementSetOnReset = false
//            )
//        }
//
//        actual fun fromJson(jsonString: String?): StopwatchConfig {
//            if (jsonString.isNullOrBlank()) {
//                return default()
//            }
//            return try {
//                Json.decodeFromString<StopwatchConfig>(jsonString) // [2]
//            } catch (e: Exception) {
//                Log.e("StopwatchConfig", "Error al deserializar JSON: ${e.message}", e)
//                default()
//            }
//        }
//
//        actual fun toJson(config: StopwatchConfig): String {
//            return Json.encodeToString(value = config)
//        }
//    }
//}
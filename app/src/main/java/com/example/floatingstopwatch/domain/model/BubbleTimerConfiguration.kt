package com.example.floatingstopwatch.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import androidx.compose.ui.graphics.Color

@Parcelize
data class BubbleTimerConfiguration(
    val backgroundResetColor: Int = Color.LightGray.copy(alpha = 0.5F).hashCode(),
    val backgroundRunningColor: Int = Color.Green.copy(alpha = 0.6F).hashCode(),
    val backgroundStopColor: Int = Color.Red.copy(alpha = 0.5F).hashCode(),
    val fontResetColor: Int = Color.Black.hashCode(),
    val fontRunningColor: Int = Color.Black.hashCode(),
    val fontStopColor: Int = Color.Black.hashCode(),
    val hasRepsCounter: Boolean = false,
    val hasSetsCounter: Boolean = false,
    val beepEnabled: Boolean = true,
    val beepTime: Int = 60
): Parcelable

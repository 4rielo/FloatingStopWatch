package com.ascarafia.floatingstopwatch.ui.presentation.permissions_screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig

@Composable
actual fun PermissionsScreen(
    modifier: Modifier,
    config: StopwatchConfig,
    launchService: (StopwatchConfig) -> Unit
) {
    LaunchedEffect(Unit) {
        launchService(config)
    }
    Box(
        modifier = modifier
            .padding(20.dp)
    ) {
        Text("Control your rest timer while inside the liveActivity.")
    }
}
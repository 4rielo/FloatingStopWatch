package com.ascarafia.floatingstopwatch.ui.presentation.permissions_screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig

@Composable
actual fun PermissionsScreen(
    modifier: Modifier,
    config: StopwatchConfig,
    launchService: (StopwatchConfig) -> Unit
) {
}
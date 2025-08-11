package com.ascarafia.floatingstopwatch

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ascarafia.floatingstopwatch.ui.presentation.main_screen.MainScreen
import com.ascarafia.floatingstopwatch.ui.presentation.main_screen.MainScreenRoot
import com.ascarafia.floatingstopwatch.ui.presentation.main_screen.MainViewModel
import com.ascarafia.floatingstopwatch.ui.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

import floatingstopwatch.composeapp.generated.resources.Res
import floatingstopwatch.composeapp.generated.resources.compose_multiplatform
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
fun App() {
    val mainViewModel: MainViewModel = koinViewModel<MainViewModel>()

    AppTheme {
        MainScreenRoot(mainViewModel)
    }
}
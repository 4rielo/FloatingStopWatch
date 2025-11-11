package com.ascarafia.floatingstopwatch.ui.presentation.main_screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig
import com.ascarafia.floatingstopwatch.ui.presentation.main_screen.Views.ConfigurationScreen
import com.ascarafia.floatingstopwatch.ui.presentation.permissions_screen.PermissionsScreen
import org.jetbrains.compose.ui.tooling.preview.Preview
@Composable
fun MainScreenRoot(
    mainViewModel: MainViewModel
) {
    MainScreen(
        launchService = { serviceConfig ->
            val config = StopwatchConfig.toJson(serviceConfig)
            mainViewModel.launchService(config)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    launchService: (stopWatchConfig: StopwatchConfig) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier
                    .padding(vertical = 20.dp),
                title = {
                    Text("Floating StopWatch")
                }
            )
        }
    ) { paddingValues ->

        var showStopwatch: Boolean by remember { mutableStateOf(false) }

        var configuration by remember { mutableStateOf(StopwatchConfig.default() ) }

        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
        ) {
            if(showStopwatch) {
                Column {
                    Icon(
                        modifier = Modifier
                            .padding(start = 15.dp, top = 15.dp)
                            .clickable(
                                enabled = true,
                                onClick = {
                                    showStopwatch = false
                                }
                            ),
                        imageVector = Icons.Filled.ArrowBackIosNew,
                        contentDescription = "GoBack to Config"
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                    ) {
                        PermissionsScreen(
                            modifier = Modifier,
                            config = configuration,
                            launchService = launchService
                        )
                    }
                }
            } else {
                ConfigurationScreen(
                    initialConfig = configuration,
                    onConfigChange = { newConfig ->
                        configuration = newConfig
                    },
                    onLaunchClick = {
                        //launchService(configuration)
                        showStopwatch = true
                    }
                )
            }
        }
    }
}


@Preview
@Composable
fun AppPreview() {
    MainScreen(
        launchService = {}
    )
}
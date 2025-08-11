package com.ascarafia.floatingstopwatch.ui.presentation.main_screen.Views

import androidx.compose.animation.core.copy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig

@Composable
fun ConfigurationScreen(
    initialConfig: StopwatchConfig,
    onConfigChange: (StopwatchConfig) -> Unit,
    onLaunchClick: () -> Unit
) {
//    var setCounterEnabled by remember { mutableStateOf(false) }
//    var beepEnabled by remember { mutableStateOf(false) }
//    var textBeepTimeSeconds by remember { mutableStateOf("60") }

//    LaunchedEffect(initialConfig) {
//        setCounterEnabled = initialConfig.hasSetCounter
//        beepEnabled = initialConfig.hasRestAlarm
//        textBeepTimeSeconds = (initialConfig.restTimeAlarm).toString()
//    }

    Column(
        modifier = Modifier
            //.padding(paddingValues)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .align(alignment = Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.Center
        ) {
            Checkbox(
                modifier = Modifier
                    .padding(0.dp),
                checked = initialConfig.hasSetCounter,
                onCheckedChange = {
                    val newConfig = StopwatchConfig(
                         it,
                        initialConfig.hasRestAlarm,
                        initialConfig.restTimeAlarm,
                        initialConfig.autoIncrementSetOnStart,
                        initialConfig.autoIncrementSetOnReset
                    )
                    onConfigChange(newConfig)
                }
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text("Incluir contador de sets")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (initialConfig.hasSetCounter) {

            Column (
                modifier = Modifier
                .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Auto-Reset contador (opcional)"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Column (
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Checkbox(
                            modifier = Modifier
                                .padding(0.dp),
                            checked = initialConfig.autoIncrementSetOnStart,
                            onCheckedChange = {
                                val newConfig = StopwatchConfig(
                                    initialConfig.hasSetCounter,
                                    initialConfig.hasRestAlarm,
                                    initialConfig.restTimeAlarm,
                                    it,
                                    false
                                )
                                onConfigChange(newConfig)
                            }
                        )
                        //Spacer(modifier = Modifier.width(5.dp))
                        Text("onStart")
                    }

                    Spacer(modifier = Modifier.width(30.dp))

                    Column (
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Checkbox(
                            modifier = Modifier
                                .padding(0.dp),
                            checked = initialConfig.autoIncrementSetOnReset,
                            onCheckedChange = {
                                val newConfig = StopwatchConfig(
                                    initialConfig.hasSetCounter,
                                    initialConfig.hasRestAlarm,
                                    initialConfig.restTimeAlarm,
                                    false,
                                    it
                                )
                                onConfigChange(newConfig)
                            }
                        )
                        //Spacer(modifier = Modifier.width(5.dp))
                        Text("onReset")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .align(alignment = Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.Center
        ) {
            Checkbox(
                modifier = Modifier
                    .padding(0.dp),
                checked = initialConfig.hasRestAlarm,
                onCheckedChange = {
                    val newConfig = StopwatchConfig(
                        initialConfig.hasSetCounter,
                        it,
                        initialConfig.restTimeAlarm,
                        initialConfig.autoIncrementSetOnStart,
                        initialConfig.autoIncrementSetOnReset
                    )
                    onConfigChange(newConfig)
                }
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text("Emitir beep cada ${initialConfig.restTimeAlarm} seg.")
        }

        TextField(
            enabled = initialConfig.hasRestAlarm,
            value = "${initialConfig.restTimeAlarm}",
            onValueChange = { inputValue ->
                val newValue = inputValue.toIntOrNull() ?: 0
                if (newValue <= 6000) {
                    val newConfig = StopwatchConfig(
                        initialConfig.hasSetCounter,
                        initialConfig.hasRestAlarm,
                        newValue,
                        initialConfig.autoIncrementSetOnStart,
                        initialConfig.autoIncrementSetOnReset
                    )
                    onConfigChange(newConfig)
                }
            },
            label = { Text("Cada cuántos segundos quiere escuchar un beep?") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                onLaunchClick()
            }
        ) {
            Text("Launch StopWatch")
        }
    }
}
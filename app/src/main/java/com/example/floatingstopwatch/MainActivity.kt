package com.example.floatingstopwatch

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import android.provider.Settings
import android.net.Uri
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.runtime.remember
import com.example.floatingstopwatch.ui.theme.FloatingStopWatchTheme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.floatingstopwatch.domain.model.BubbleTimerConfiguration


class MainActivity : ComponentActivity() {

    private var configurationOverlay: BubbleTimerConfiguration = BubbleTimerConfiguration()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FloatingStopWatchTheme {
                var setCounterEnabled by remember { mutableStateOf(false) }
                var beepEnabled by remember { mutableStateOf(false) }
                var text by remember { mutableStateOf("60") }

                var bubbleTimerConfiguration by remember { mutableStateOf(
                    BubbleTimerConfiguration(
                        beepEnabled = beepEnabled,
                        beepTime = text.toInt(),
                        hasSetsCounter = setCounterEnabled
                    )
                ) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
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
                                checked = setCounterEnabled,
                                onCheckedChange = { setCounterEnabled = it }
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Incluir contador de sets")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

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
                                checked = beepEnabled,
                                onCheckedChange = { beepEnabled = it }
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Emitir beep cada ${text} seg.")
                        }

                        TextField(
                            enabled = beepEnabled,
                            value = text,
                            onValueChange = {
                                val newValue = it.toIntOrNull() ?: 0
                                if (newValue <= 6000) text = it
                            },
                            label = { Text("Cada cuántos segundos quiere escuchar un beep?") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Button(onClick = {
                                val beepTime = try {
                                    text.toInt() * 10
                                } catch (e: Exception) {
                                    600
                                }
                                val configuration = BubbleTimerConfiguration(
                                    hasSetsCounter = setCounterEnabled,
                                    beepEnabled = beepEnabled,
                                    beepTime = beepTime
                                )
                                if (Settings.canDrawOverlays(this@MainActivity)) {
                                    iniciarServicioBurbuja(configuration)
                                } else {
                                    pedirPermisoOverlay(configuration)
                                }
                            }) {
                                Text("Mostrar StopWatch")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun pedirPermisoOverlay(configuration: BubbleTimerConfiguration) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        configurationOverlay = configuration
        requestPermissionLauncher.launch(intent)
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Settings.canDrawOverlays(this)) {
            iniciarServicioBurbuja(configurationOverlay)
        }
    }

    private fun iniciarServicioBurbuja(configuration: BubbleTimerConfiguration) {
        Log.d("RUN", "Initializing bubble service")
        iniciarBurbujaComposable(configuration)
    }

    private fun iniciarBurbujaLayout() {
        val intent = Intent(this, BubbleService::class.java)
        ContextCompat.startForegroundService(this, intent)
    }

    private fun iniciarBurbujaComposable(configuration: BubbleTimerConfiguration) {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${this.packageName}")
            )
            startActivity(intent)
        } else {
            Log.d("RUN", "Starting foreground service")
            val intent = Intent(this, BubbleServiceComposable::class.java)
            intent.putExtra("bubble_config", configuration)
            ContextCompat.startForegroundService(this, intent)
        }
    }

    @Composable
    fun BubbleAppButton(configuration: BubbleTimerConfiguration) {
        val hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(this)) }

        Box(
            modifier = Modifier
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    iniciarServicioBurbuja(configuration) // Iniciar burbuja si ya hay permiso
                } else {
                    pedirPermisoOverlay(configuration) // Pedir permiso si no está concedido
                }
            }) {
                Text("Mostrar StopWatch")
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FloatingStopWatchTheme {
        Greeting("Android")
    }
}


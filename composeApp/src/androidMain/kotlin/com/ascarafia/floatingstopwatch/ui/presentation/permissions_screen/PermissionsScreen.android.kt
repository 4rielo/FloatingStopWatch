package com.ascarafia.floatingstopwatch.ui.presentation.permissions_screen


import android.content.Intent
import androidx.compose.runtime.Composable
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.window.area.WindowAreaController
import androidx.window.core.ExperimentalWindowApi
import kotlinx.coroutines.launch

@OptIn(ExperimentalWindowApi::class)
@Composable
actual fun PermissionsScreen(
    modifier: Modifier,
    config: StopwatchConfig,
    launchService: (StopwatchConfig) -> Unit
) {
    val context = LocalContext.current
    var hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var snackbarShownOnce by remember { mutableStateOf(false) }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        hasOverlayPermission = Settings.canDrawOverlays(context)
        if (hasOverlayPermission) {
            Toast.makeText(context, "Launching StopWatch Bubble", Toast.LENGTH_LONG).show()
            Log.d("PermissionsScreen", "Overlay permission granted after returning from settings.")
            launchService(config)
        } else {
            Toast.makeText(context, "Permiso de superposición DENEGADO", Toast.LENGTH_LONG).show()
            Log.d("PermissionsScreen", "Overlay permission still denied after returning from settings.")
        }
        snackbarShownOnce = false
    }

    val windowAreaController = WindowAreaController.getOrCreate()

    LaunchedEffect(hasOverlayPermission) {
        if (!hasOverlayPermission && !snackbarShownOnce) {
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Se necesita permiso para mostrar sobre otras apps.",
                    actionLabel = "Otorgar Permiso",
                    duration = SnackbarDuration.Long
                )
                if (result == SnackbarResult.ActionPerformed) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        "package:${context.packageName}".toUri()
                    )
                    overlayPermissionLauncher.launch(intent)
                }
                snackbarShownOnce = true
            }
        } else if (hasOverlayPermission) {
            Log.d("PermissionsScreen", "Overlay permission is granted. Proceeding to launch with config: $config.")

            launchService(config)
            Toast.makeText(context, "Permiso concedido. Iniciando...", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            if (hasOverlayPermission) {
                Text("Permiso concedido. Funcionalidad activa.")
            } else {
                Button(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            "package:${context.packageName}".toUri()
                        )
                        overlayPermissionLauncher.launch(intent)
                    }
                ) {
                    Text("Otorgar permisos")
                }
            }
        }
    }
}

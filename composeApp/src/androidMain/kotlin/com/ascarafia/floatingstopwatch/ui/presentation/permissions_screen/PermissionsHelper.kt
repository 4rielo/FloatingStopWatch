package com.ascarafia.floatingstopwatch.ui.presentation.permissions_screen

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat.startActivity
import com.ascarafia.floatingstopwatch.domain.model.StopwatchConfig

class PermissionsHelper {

    private fun pedirPermisoOverlay(configuration: StopwatchConfig) {
//        val intent = Intent(
//            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
//            //Uri.parse("package:$packageName")
//        )
//    configurationOverlay = configuration
        //requestPermissionLauncher.launch(intent)
    }

//    private val requestPermissionLauncher = registerForActivityResult(
//        ActivityResultContracts.StartActivityForResult()
//    ) {
//        if (Settings.canDrawOverlays(context)) {
//            iniciarServicioBurbuja(configurationOverlay)
//        }
//    }

    private fun iniciarServicioBurbuja(configuration: StopwatchConfig) {
        Log.d("RUN", "Initializing bubble service")
        iniciarBurbujaComposable(configuration)
    }

    private fun iniciarBurbujaComposable(configuration: StopwatchConfig) {
//        val intent = Intent(
//            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
//            Uri.parse("package:${this.packageName}")
//        )
//        startActivity(intent)
    }
}
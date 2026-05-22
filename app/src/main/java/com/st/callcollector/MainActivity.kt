package com.st.callcollector

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import com.st.callcollector.ui.dashboard.MainDashboardScreen
import com.st.callcollector.ui.theme.CallCollectorTheme

class MainActivity : ComponentActivity() {

    private val requiredPermissions = arrayOf(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_PHONE_STATE,
    )

    private val permissionGrantedState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        permissionGrantedState.value = allPermissionsGranted()
        setContent {
            CallCollectorTheme(darkTheme = true) {
                val permissionsGranted by permissionGrantedState
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions(),
                ) { result ->
                    permissionGrantedState.value = result.values.all { it }
                }
                MainDashboardScreen(
                    permissionsGranted = permissionsGranted,
                    onRequestPermissions = { permissionLauncher.launch(requiredPermissions) },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        permissionGrantedState.value = allPermissionsGranted()
        if (permissionGrantedState.value && hasActiveSession()) {
            val userId = SessionUserId.resolve(this)
            if (userId.isNotBlank()) {
                CallDatabase(this).reassignEmptyUserId(userId)
            }
            val serviceIntent = Intent(this, CallMonitorService::class.java)
            startForegroundService(serviceIntent)
            // Retry unsynced (PENDING/FAILED) calls when app returns to foreground.
            CallDetectionService(applicationContext).syncNow()
        }
    }

    override fun onPause() {
        super.onPause()
        // Keep foreground service running in background.
    }

    private fun allPermissionsGranted(): Boolean = requiredPermissions.all {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasActiveSession(): Boolean {
        val prefs = getSharedPreferences("callcollector", MODE_PRIVATE)
        return !prefs.getString("token", null).isNullOrBlank()
    }
}

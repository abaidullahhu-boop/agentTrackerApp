package com.st.callcollector

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val requiredPermissions = arrayOf(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_PHONE_STATE
    )

    private lateinit var statusText: TextView
    private lateinit var permissionButton: Button
    private lateinit var callDetectionService: CallDetectionService

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            updateUI()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        permissionButton = findViewById(R.id.permissionButton)
        callDetectionService = CallDetectionService(this)

        permissionButton.setOnClickListener {
            permissionLauncher.launch(requiredPermissions)
        }

        updateUI()
    }

    override fun onResume() {
        super.onResume()
        if (allPermissionsGranted()) {
            callDetectionService.start()
        }
    }

    override fun onPause() {
        super.onPause()
        callDetectionService.stop()
    }

    private fun allPermissionsGranted(): Boolean {
        return requiredPermissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun updateUI() {
        if (allPermissionsGranted()) {
            statusText.text = "✅ Agent is active\nListening for calls..."
            permissionButton.text = "Permissions Granted"
            permissionButton.isEnabled = false
        } else {
            statusText.text = "⚠️ Permissions needed\nTap button below to grant"
            permissionButton.text = "Grant Permissions"
            permissionButton.isEnabled = true
        }
    }
}
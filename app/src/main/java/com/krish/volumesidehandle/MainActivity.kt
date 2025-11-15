package com.krish.volumesidehandle

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "VolumeSideHandle"
    }

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d(TAG, "Overlay permission result received")
        if (checkOverlayPermission()) {
            Log.d(TAG, "Overlay permission granted, starting service")
            startOverlayService()
            finish()
        } else {
            Log.d(TAG, "Overlay permission denied")
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity created")

        if (checkOverlayPermission()) {
            Log.d(TAG, "Overlay permission already granted, starting service")
            startOverlayService()
            finish()
        } else {
            Log.d(TAG, "Requesting overlay permission")
            requestOverlayPermission()
        }
    }

    private fun checkOverlayPermission(): Boolean {
        val hasPermission = Settings.canDrawOverlays(this)
        Log.d(TAG, "Check overlay permission: $hasPermission")
        return hasPermission
    }

    private fun requestOverlayPermission() {
        Log.d(TAG, "Opening overlay permission settings")
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlayPermissionLauncher.launch(intent)
    }

    private fun startOverlayService() {
        Log.d(TAG, "Starting VolumeOverlayService")
        val serviceIntent = Intent(this, VolumeOverlayService::class.java)

        try {
            // Use startService instead of startForegroundService
            startService(serviceIntent)
            Log.d(TAG, "Service started successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start service: ${e.message}")
        }
    }
}
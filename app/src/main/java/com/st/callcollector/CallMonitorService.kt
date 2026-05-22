package com.st.callcollector

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class CallMonitorService : Service() {

    private val tag = "CallCollector"
    private lateinit var callDetectionService: CallDetectionService

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("callcollector", MODE_PRIVATE)
        val token = prefs.getString("token", null)
        if (token.isNullOrBlank()) {
            Log.d(tag, "No active session; stopping service")
            stopSelf()
            return
        }
        callDetectionService = CallDetectionService(this)
        createNotificationChannel()
        startForeground(
            1,
            buildNotification(),
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
        callDetectionService.start()
        Log.d(tag, "Background service started")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        callDetectionService.stop()
        Log.d(tag, "Background service stopped")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        return Notification.Builder(this, "call_monitor")
            .setContentTitle("Call Collector")
            .setContentText("Monitoring calls in background...")
            .setSmallIcon(android.R.drawable.ic_menu_call)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            "call_monitor",
            "Call Monitor",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Monitors calls in background"
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}

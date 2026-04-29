package com.st.callcollector

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("CallCollector", "Boot detected - starting service")
            val serviceIntent = Intent(context, CallMonitorService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}

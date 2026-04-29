package com.st.callcollector

import android.content.Context
import android.database.Cursor
import android.provider.CallLog
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CallDetectionService(private val context: Context) {

    private val TAG = "CallCollector"
    private var lastState = TelephonyManager.CALL_STATE_IDLE
    private val db: CallDatabase? = try {
        CallDatabase(context)
    } catch (t: Throwable) {
        Log.e(TAG, "❌ SQLite DB init failed", t)
        null
    }

    private val phoneStateListener = object : PhoneStateListener() {
        @Deprecated("Deprecated in Java")
        override fun onCallStateChanged(state: Int, phoneNumber: String?) {
            when (state) {
                TelephonyManager.CALL_STATE_RINGING -> {
                    Log.d(TAG, "📞 Phone ringing: $phoneNumber")
                    lastState = state
                }
                TelephonyManager.CALL_STATE_OFFHOOK -> {
                    Log.d(TAG, "📲 Call started")
                    lastState = state
                }
                TelephonyManager.CALL_STATE_IDLE -> {
                    if (lastState != TelephonyManager.CALL_STATE_IDLE) {
                        Log.d(TAG, "📵 Call ended — saving to database...")
                        android.os.Handler(android.os.Looper.getMainLooper())
                            .postDelayed({ readAndSaveCallLog() }, 1000)
                    }
                    lastState = state
                }
            }
        }
    }

    fun start() {
        val telephonyManager =
            context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        @Suppress("DEPRECATION")
        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
        Log.d(TAG, "✅ Call detection started")
    }

    fun stop() {
        val telephonyManager =
            context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        @Suppress("DEPRECATION")
        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
        Log.d(TAG, "🛑 Call detection stopped")
    }

    private fun readAndSaveCallLog() {
        try {
            val cursor: Cursor? = context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(
                    CallLog.Calls.NUMBER,
                    CallLog.Calls.DURATION,
                    CallLog.Calls.TYPE,
                    CallLog.Calls.DATE
                ),
                null, null,
                CallLog.Calls.DATE + " DESC"
            )

            cursor?.use {
                if (it.moveToFirst()) {
                    val number = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER))
                    val duration = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DURATION))
                    val type = it.getInt(it.getColumnIndexOrThrow(CallLog.Calls.TYPE))
                    val date = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DATE))

                    val entity = CallEntity(
                        number = number ?: "unknown",
                        duration = duration,
                        type = CallRecord.typeFromInt(type),
                        timestamp = date,
                        syncStatus = SyncStatus.PENDING
                    )

                    CoroutineScope(Dispatchers.IO).launch {
                        val safeDb = db
                        if (safeDb == null) {
                            Log.e(TAG, "DB not initialized; skipping insert for $number")
                            return@launch
                        }
                        try {
                            safeDb.insert(entity)
                            Log.d(
                                TAG,
                                "💾 Saved to DB: $number | ${CallRecord.typeFromInt(type)} | ${duration}s"
                            )
                        } catch (t: Throwable) {
                            Log.e(TAG, "❌ DB insert failed for $number", t)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error: ${e.message}")
        }
    }
}
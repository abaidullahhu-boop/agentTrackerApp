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
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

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

    fun syncNow() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val safeDb = db
                if (safeDb == null) {
                    Log.e(TAG, "DB not initialized; skipping manual sync")
                    return@launch
                }
                syncPendingCalls(safeDb)
            } catch (t: Throwable) {
                Log.e(TAG, "Manual sync crashed", t)
            }
        }
    }

    suspend fun syncNowWithResult(): SyncSummary {
        val safeDb = db ?: return SyncSummary(
            totalPending = 0,
            syncedCount = 0,
            failedCount = 0,
            skippedMissingCredentials = true
        )
        return syncPendingCalls(safeDb)
    }

    private fun readAndSaveCallLog() {
        try {
            val token = context.getSharedPreferences("callcollector", Context.MODE_PRIVATE)
                .getString("token", null)
            if (token.isNullOrBlank()) {
                Log.d(TAG, "Skipping call capture: user logged out")
                return
            }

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

                    val userId = SessionUserId.resolve(context)
                    if (userId.isBlank()) {
                        Log.w(TAG, "Skipping call capture: missing userId")
                        return
                    }

                    val entity = CallEntity(
                        userId = userId,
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
                            syncPendingCalls(safeDb)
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

    private fun syncPendingCalls(db: CallDatabase): SyncSummary {
        val prefs = context.getSharedPreferences("callcollector", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null).orEmpty()
        val userId = SessionUserId.resolve(context)

        if (token.isBlank() || userId.isBlank()) {
            Log.w(TAG, "Skipping sync: missing token or userId")
            return SyncSummary(
                totalPending = 0,
                syncedCount = 0,
                failedCount = 0,
                skippedMissingCredentials = true
            )
        }

        val reassigned = db.reassignEmptyUserId(userId)
        if (reassigned > 0) {
            Log.d(TAG, "Reassigned $reassigned call(s) to userId=$userId")
        }

        val pendingCalls = db.getPending(userId)
        var syncedCount = 0
        var failedCount = 0
        for (call in pendingCalls) {
            val synced = uploadCallLog(call, token, userId)
            if (synced) {
                db.markSynced(call.id)
                syncedCount += 1
            } else {
                db.markFailed(call.id)
                failedCount += 1
            }
        }
        return SyncSummary(
            totalPending = pendingCalls.size,
            syncedCount = syncedCount,
            failedCount = failedCount,
            skippedMissingCredentials = false
        )
    }

    private fun uploadCallLog(call: CallEntity, token: String, userId: String): Boolean {
        val apiBaseUrl = CrmConfig.getBaseUrl(context)
        if (apiBaseUrl.isNullOrBlank()) {
            Log.w(TAG, "Skipping upload: CRM base URL not configured")
            return false
        }
        return try {
            val url = URL("$apiBaseUrl/api/call-logs")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Authorization", "Bearer $token")
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "*/*")
            conn.doOutput = true
            conn.connectTimeout = 10000
            conn.readTimeout = 10000

            val payload = JSONObject().apply {
                put("user_id", userId)
                put("phone_number", call.number)
                put("call_duration", call.duration)
                put("call_time", Instant.ofEpochMilli(call.timestamp).toString())
                put("call_type", call.type)
            }

            OutputStreamWriter(conn.outputStream).use { it.write(payload.toString()) }

            val responseCode = conn.responseCode
            val responseBody = if (responseCode in 200..299) {
                conn.inputStream.bufferedReader().readText()
            } else {
                conn.errorStream?.bufferedReader()?.readText() ?: ""
            }

            val bodySummary = responseBody.take(200).replace("\n", " ")
            Log.d(TAG, "Sync response code=$responseCode body=$bodySummary")
            responseCode in 200..299
        } catch (e: Exception) {
            Log.e(TAG, "Call-log upload failed for id=${call.id}: ${e.message}")
            false
        }
    }

    data class SyncSummary(
        val totalPending: Int,
        val syncedCount: Int,
        val failedCount: Int,
        val skippedMissingCredentials: Boolean,
    )
}
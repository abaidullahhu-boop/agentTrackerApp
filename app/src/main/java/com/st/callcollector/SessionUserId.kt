package com.st.callcollector

import android.content.Context
import android.util.Base64
import org.json.JSONObject

/**
 * Single source of truth for the active CRM user id (login prefs, then JWT claims).
 */
object SessionUserId {

    fun resolve(context: Context): String {
        val prefs = context.getSharedPreferences("callcollector", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null).orEmpty()
        return prefs.getString("userId", null).orEmpty().ifBlank {
            extractFromToken(token)
        }
    }

    fun extractFromToken(token: String): String {
        if (token.isBlank()) return ""
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return ""
            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP))
            val json = JSONObject(payload)
            when {
                json.has("user_id") && !json.isNull("user_id") -> json.getString("user_id")
                json.has("userId") && !json.isNull("userId") -> json.getString("userId")
                json.has("sub") && !json.isNull("sub") -> json.getString("sub")
                json.has("id") && !json.isNull("id") -> json.getString("id")
                else -> ""
            }
        } catch (_: Exception) {
            ""
        }
    }
}

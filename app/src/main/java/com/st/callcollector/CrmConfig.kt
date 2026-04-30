package com.st.callcollector

import android.content.Context

object CrmConfig {
    private const val PREFS_NAME = "callcollector"
    private const val KEY_CRM_BASE_URL = "crm_base_url"

    fun getBaseUrl(context: Context): String? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CRM_BASE_URL, null)
        return raw?.trim()?.takeIf { it.isNotEmpty() }
    }

    fun saveBaseUrl(context: Context, input: String): String? {
        val normalized = normalize(input) ?: return null
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CRM_BASE_URL, normalized)
            .apply()
        return normalized
    }

    fun normalize(input: String): String? {
        val trimmed = input.trim().removeSuffix("/")
        if (trimmed.isEmpty()) return null
        val prefixed = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return prefixed.removeSuffix("/").takeIf { isSupportedHttpUrl(it) }
    }

    private fun isSupportedHttpUrl(url: String): Boolean {
        return url.startsWith("http://") || url.startsWith("https://")
    }
}

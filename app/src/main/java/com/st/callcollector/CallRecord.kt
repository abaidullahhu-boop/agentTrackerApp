package com.st.callcollector

data class CallRecord(
    val number: String,
    val duration: Long,
    val type: String,
    val timestamp: Long
) {
    companion object {
        fun typeFromInt(type: Int): String = when (type) {
            1 -> "INCOMING"
            2 -> "OUTGOING"
            3 -> "MISSED"
            else -> "UNKNOWN"
        }
    }
}
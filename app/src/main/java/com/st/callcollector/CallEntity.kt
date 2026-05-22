package com.st.callcollector

enum class SyncStatus { PENDING, SYNCED, FAILED }

data class CallEntity(
    val id: Int = 0,
    val userId: String,
    val number: String,
    val duration: Long,
    val type: String,
    val timestamp: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING
)

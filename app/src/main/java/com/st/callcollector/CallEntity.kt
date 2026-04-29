package com.st.callcollector

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SyncStatus { PENDING, SYNCED, FAILED }

@Entity(tableName = "calls")
data class CallEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val number: String,
    val duration: Long,
    val type: String,
    val timestamp: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING
)


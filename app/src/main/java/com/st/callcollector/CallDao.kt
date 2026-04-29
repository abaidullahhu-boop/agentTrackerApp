package com.st.callcollector

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface CallDao {

    @Insert
    suspend fun insert(call: CallEntity)

    @Query("SELECT * FROM calls WHERE syncStatus = 'PENDING'")
    suspend fun getPending(): List<CallEntity>

    @Query("SELECT * FROM calls ORDER BY timestamp DESC")
    suspend fun getAll(): List<CallEntity>

    @Update
    suspend fun update(call: CallEntity)

    @Query("UPDATE calls SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markSynced(id: Int)

    @Query("UPDATE calls SET syncStatus = 'FAILED' WHERE id = :id")
    suspend fun markFailed(id: Int)
}


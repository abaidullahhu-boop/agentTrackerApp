package com.st.callcollector

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CallDatabase(context: Context) :
    SQLiteOpenHelper(context, "call_collector_db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE calls (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                number TEXT,
                userId TEXT,
                duration INTEGER,
                type TEXT,
                timestamp INTEGER,
                syncStatus TEXT DEFAULT 'PENDING'
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE calls ADD COLUMN userId TEXT DEFAULT ''")
        }
    }

    fun insert(call: CallEntity) {
        val values = ContentValues().apply {
            put("number", call.number)
            put("userId", call.userId)
            put("duration", call.duration)
            put("type", call.type)
            put("timestamp", call.timestamp)
            put("syncStatus", "PENDING")
        }
        writableDatabase.insert("calls", null, values)
    }

    fun getPending(userId: String): List<CallEntity> {
        val list = mutableListOf<CallEntity>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM calls WHERE syncStatus IN ('PENDING','FAILED') AND userId = ?",
            arrayOf(userId)
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(rowToCallEntity(it))
            }
        }
        return list
    }

    fun getTotalCount(userId: String): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM calls WHERE userId = ?",
            arrayOf(userId)
        ).use { c ->
            if (c.moveToFirst()) return c.getLong(0).toInt()
        }
        return 0
    }

    /** Newest calls first */
    fun getRecentCalls(userId: String, limit: Int): List<CallEntity> {
        val list = mutableListOf<CallEntity>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM calls WHERE userId = ? ORDER BY timestamp DESC LIMIT ?",
            arrayOf(userId, limit.toString())
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(rowToCallEntity(it))
            }
        }
        return list
    }

    fun getPendingCount(userId: String): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM calls WHERE syncStatus = 'PENDING' AND userId = ?",
            arrayOf(userId)
        ).use { c ->
            if (c.moveToFirst()) return c.getLong(0).toInt()
        }
        return 0
    }

    private fun rowToCallEntity(it: Cursor): CallEntity {
        val syncStr = it.getString(it.getColumnIndexOrThrow("syncStatus"))
        val sync = when (syncStr) {
            "SYNCED" -> SyncStatus.SYNCED
            "FAILED" -> SyncStatus.FAILED
            else -> SyncStatus.PENDING
        }
        return CallEntity(
            id = it.getInt(it.getColumnIndexOrThrow("id")),
            userId = it.getString(it.getColumnIndexOrThrow("userId")) ?: "",
            number = it.getString(it.getColumnIndexOrThrow("number")) ?: "",
            duration = it.getLong(it.getColumnIndexOrThrow("duration")),
            type = it.getString(it.getColumnIndexOrThrow("type")) ?: "",
            timestamp = it.getLong(it.getColumnIndexOrThrow("timestamp")),
            syncStatus = sync
        )
    }

    fun markSynced(id: Int) {
        val values = ContentValues().apply { put("syncStatus", "SYNCED") }
        writableDatabase.update("calls", values, "id = ?", arrayOf(id.toString()))
    }

    fun markFailed(id: Int) {
        val values = ContentValues().apply { put("syncStatus", "FAILED") }
        writableDatabase.update("calls", values, "id = ?", arrayOf(id.toString()))
    }

    /** Rows captured before userId was aligned with login are still visible after fix. */
    fun reassignEmptyUserId(toUserId: String): Int {
        if (toUserId.isBlank()) return 0
        return writableDatabase.update(
            "calls",
            ContentValues().apply { put("userId", toUserId) },
            "userId IS NULL OR userId = ''",
            null,
        )
    }
}

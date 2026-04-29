package com.st.callcollector

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CallDatabase(context: Context) :
    SQLiteOpenHelper(context, "call_collector_db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE calls (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                number TEXT,
                duration INTEGER,
                type TEXT,
                timestamp INTEGER,
                syncStatus TEXT DEFAULT 'PENDING'
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS calls")
        onCreate(db)
    }

    fun insert(call: CallEntity) {
        val values = ContentValues().apply {
            put("number", call.number)
            put("duration", call.duration)
            put("type", call.type)
            put("timestamp", call.timestamp)
            put("syncStatus", "PENDING")
        }
        writableDatabase.insert("calls", null, values)
    }

    fun getPending(): List<CallEntity> {
        val list = mutableListOf<CallEntity>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM calls WHERE syncStatus = 'PENDING'", null
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(CallEntity(
                    id         = it.getInt(it.getColumnIndexOrThrow("id")),
                    number     = it.getString(it.getColumnIndexOrThrow("number")),
                    duration   = it.getLong(it.getColumnIndexOrThrow("duration")),
                    type       = it.getString(it.getColumnIndexOrThrow("type")),
                    timestamp  = it.getLong(it.getColumnIndexOrThrow("timestamp")),
                    syncStatus = SyncStatus.PENDING
                ))
            }
        }
        return list
    }

    fun markSynced(id: Int) {
        val values = ContentValues().apply { put("syncStatus", "SYNCED") }
        writableDatabase.update("calls", values, "id = ?", arrayOf(id.toString()))
    }

    fun markFailed(id: Int) {
        val values = ContentValues().apply { put("syncStatus", "FAILED") }
        writableDatabase.update("calls", values, "id = ?", arrayOf(id.toString()))
    }
}

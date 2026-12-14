package com.clonebot.studio.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File

class CloneDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "clonebot_master.db"
        private const val DATABASE_VERSION = 1
    }

    private val appContext = context.applicationContext

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS clones (
                instanceId TEXT PRIMARY KEY,
                label TEXT NOT NULL,
                packageName TEXT NOT NULL,
                badgeColor TEXT NOT NULL,
                isArmed INTEGER NOT NULL DEFAULT 0,
                lastStatus TEXT NOT NULL DEFAULT 'Idle',
                createdAt INTEGER NOT NULL
            )
            """
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tasks (
                instanceId TEXT PRIMARY KEY,
                prompt TEXT NOT NULL,
                stepsJson TEXT NOT NULL,
                repeatIntervalMinutes INTEGER NOT NULL DEFAULT 60,
                isContinuous INTEGER NOT NULL DEFAULT 1,
                startEpoch INTEGER NOT NULL
            )
            """
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                instanceId TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                message TEXT NOT NULL,
                status TEXT NOT NULL
            )
            """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS logs")
        db.execSQL("DROP TABLE IF EXISTS tasks")
        db.execSQL("DROP TABLE IF EXISTS clones")
        onCreate(db)
    }

    fun getCloneDatabase(instanceId: Int): SQLiteDatabase {
        val dbFile = File(appContext.getDatabasePath("instance_$instanceId.db").path)
        val parent = dbFile.parentFile
        if (parent != null && !parent.exists()) {
            parent.mkdirs()
        }
        val db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS isolated_kv (
                key TEXT PRIMARY KEY,
                value TEXT
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS web_session (
                url TEXT PRIMARY KEY,
                cookies TEXT,
                updatedAt INTEGER
            )
            """
        )
        return db
    }
}

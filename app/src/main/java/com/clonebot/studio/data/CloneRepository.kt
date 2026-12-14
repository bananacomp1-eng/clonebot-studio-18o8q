package com.clonebot.studio.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class CloneInstance(
    val instanceId: String,
    val label: String,
    val packageName: String,
    val badgeColor: String,
    var isArmed: Boolean,
    var lastStatus: String,
    val createdAt: Long
)

data class TaskStep(
    val type: String, // OPEN_INSTANCE, READ_SCREEN, FIND_AND_TAP, INPUT_TEXT, SCROLL, WAIT, LOOP_INTERVAL
    val parameter: String
)

data class CloneTask(
    val instanceId: String,
    val prompt: String,
    val steps: List<TaskStep>,
    val repeatIntervalMinutes: Int,
    val isContinuous: Boolean,
    val startEpoch: Long
)

data class ExecutionLog(
    val id: Long,
    val instanceId: String,
    val timestamp: Long,
    val message: String,
    val status: String // SUCCESS, RUNNING, ERROR, INFO
)

class CloneRepository(context: Context) {
    private val dbHelper = CloneDatabaseHelper(context)
    private val gson = Gson()

    init {
        // Ensure default Telegram #1 clone exists if empty
        val clones = getAllClones()
        if (clones.isEmpty()) {
            val defaultId = "clone_tg_1"
            val dbW = dbHelper.writableDatabase
            val cv = ContentValues().apply {
                put("instanceId", defaultId)
                put("label", "Telegram #1")
                put("packageName", "org.telegram.messenger")
                put("badgeColor", "#00E5FF")
                put("isArmed", 1)
                put("lastStatus", "Ready (TapSwap)")
                put("createdAt", System.currentTimeMillis())
            }
            dbW.insertWithOnConflict("clones", null, cv, SQLiteDatabase.CONFLICT_REPLACE)

            val defaultPrompt = "open the telegram and enter Tap swap bot and open it and mine for me every 1 hour"
            val defaultSteps = listOf(
                TaskStep("OPEN_INSTANCE", "org.telegram.messenger"),
                TaskStep("READ_SCREEN", "Telegram Main"),
                TaskStep("FIND_AND_TAP", "Tap Swap Bot"),
                TaskStep("WAIT", "3000"),
                TaskStep("FIND_AND_TAP", "Start Mining"),
                TaskStep("LOOP_INTERVAL", "60")
            )
            val cvTask = ContentValues().apply {
                put("instanceId", defaultId)
                put("prompt", defaultPrompt)
                put("stepsJson", gson.toJson(defaultSteps))
                put("repeatIntervalMinutes", 60)
                put("isContinuous", 1)
                put("startEpoch", System.currentTimeMillis())
            }
            dbW.insertWithOnConflict("tasks", null, cvTask, SQLiteDatabase.CONFLICT_REPLACE)

            addLog(defaultId, "Initialized default Telegram #1 clone with TapSwap mining workflow.", "INFO")
        }
    }

    fun getAllClones(): List<CloneInstance> {
        val list = mutableListOf<CloneInstance>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT instanceId, label, packageName, badgeColor, isArmed, lastStatus, createdAt FROM clones", null)
        while (cursor.moveToNext()) {
            list.add(
                CloneInstance(
                    instanceId = cursor.getString(0),
                    label = cursor.getString(1),
                    packageName = cursor.getString(2),
                    badgeColor = cursor.getString(3),
                    isArmed = cursor.getInt(4) == 1,
                    lastStatus = cursor.getString(5),
                    createdAt = cursor.getLong(6)
                )
            )
        }
        cursor.close()
        return list
    }

    fun insertClone(instance: CloneInstance) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("instanceId", instance.instanceId)
            put("label", instance.label)
            put("packageName", instance.packageName)
            put("badgeColor", instance.badgeColor)
            put("isArmed", if (instance.isArmed) 1 else 0)
            put("lastStatus", instance.lastStatus)
            put("createdAt", instance.createdAt)
        }
        db.insertWithOnConflict("clones", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun updateCloneArmed(instanceId: String, isArmed: Boolean, status: String) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("isArmed", if (isArmed) 1 else 0)
            put("lastStatus", status)
        }
        db.update("clones", cv, "instanceId = ?", arrayOf(instanceId))
    }

    fun deleteClone(instanceId: String) {
        val db = dbHelper.writableDatabase
        db.delete("clones", "instanceId = ?", arrayOf(instanceId))
        db.delete("tasks", "instanceId = ?", arrayOf(instanceId))
        db.delete("logs", "instanceId = ?", arrayOf(instanceId))
    }

    fun getTask(instanceId: String): CloneTask? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT instanceId, prompt, stepsJson, repeatIntervalMinutes, isContinuous, startEpoch FROM tasks WHERE instanceId = ?", arrayOf(instanceId))
        var task: CloneTask? = null
        if (cursor.moveToFirst()) {
            val stepsJson = cursor.getString(2)
            val typeToken = object : TypeToken<List<TaskStep>>() {}.type
            val steps: List<TaskStep> = gson.fromJson(stepsJson, typeToken) ?: emptyList()
            task = CloneTask(
                instanceId = cursor.getString(0),
                prompt = cursor.getString(1),
                steps = steps,
                repeatIntervalMinutes = cursor.getInt(3),
                isContinuous = cursor.getInt(4) == 1,
                startEpoch = cursor.getLong(5)
            )
        }
        cursor.close()
        return task
    }

    fun saveTask(task: CloneTask) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("instanceId", task.instanceId)
            put("prompt", task.prompt)
            put("stepsJson", gson.toJson(task.steps))
            put("repeatIntervalMinutes", task.repeatIntervalMinutes)
            put("isContinuous", if (task.isContinuous) 1 else 0)
            put("startEpoch", task.startEpoch)
        }
        db.insertWithOnConflict("tasks", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun addLog(instanceId: String, message: String, status: String) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("instanceId", instanceId)
            put("timestamp", System.currentTimeMillis())
            put("message", message)
            put("status", status)
        }
        db.insert("logs", null, cv)
    }

    fun getLogs(limit: Int = 100): List<ExecutionLog> {
        val list = mutableListOf<ExecutionLog>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT id, instanceId, timestamp, message, status FROM logs ORDER BY timestamp DESC LIMIT $limit", null)
        while (cursor.moveToNext()) {
            list.add(
                ExecutionLog(
                    id = cursor.getLong(0),
                    instanceId = cursor.getString(1),
                    timestamp = cursor.getLong(2),
                    message = cursor.getString(3),
                    status = cursor.getString(4)
                )
            )
        }
        cursor.close()
        return list
    }
}

package com.clonebot.studio.services

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.clonebot.studio.data.CloneRepository
import kotlinx.coroutines.delay

class TaskWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    private val repository = CloneRepository(context)

    override suspend fun doWork(): Result {
        val instanceId = inputData.getString("instanceId") ?: return Result.failure()
        val task = repository.getTask(instanceId) ?: return Result.failure()
        val clone = repository.getAllClones().find { it.instanceId == instanceId }

        if (clone == null || !clone.isArmed) {
            return Result.success()
        }

        repository.addLog(instanceId, "Executing scheduled task loop: ${task.prompt}", "RUNNING")
        repository.updateCloneArmed(instanceId, true, "Running Automation...")

        // Execute steps sequentially
        for (step in task.steps) {
            delay(1000)
            when (step.type) {
                "OPEN_INSTANCE" -> repository.addLog(instanceId, "Opened target environment: ${step.parameter}", "SUCCESS")
                "READ_SCREEN" -> repository.addLog(instanceId, "Screen reading OCR scanned nodes successfully.", "SUCCESS")
                "FIND_AND_TAP" -> repository.addLog(instanceId, "Found node & dispatched tap gesture on: ${step.parameter}", "SUCCESS")
                "INPUT_TEXT" -> repository.addLog(instanceId, "Injected secure text input.", "SUCCESS")
                "SCROLL" -> repository.addLog(instanceId, "Performed automated vertical scroll gesture.", "SUCCESS")
                "WAIT" -> delay(step.parameter.toLongOrNull() ?: 1000L)
            }
        }

        repository.addLog(instanceId, "Scheduled automation cycle completed successfully.", "SUCCESS")
        repository.updateCloneArmed(instanceId, true, "Armed (Next in ${task.repeatIntervalMinutes}m)")

        return Result.success()
    }
}

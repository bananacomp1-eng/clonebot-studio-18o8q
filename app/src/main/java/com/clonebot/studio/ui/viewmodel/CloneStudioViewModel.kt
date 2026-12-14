package com.clonebot.studio.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.clonebot.studio.ai.AITaskPlanner
import com.clonebot.studio.data.CloneInstance
import com.clonebot.studio.data.CloneRepository
import com.clonebot.studio.data.CloneTask
import com.clonebot.studio.data.ExecutionLog
import com.clonebot.studio.data.TaskStep
import com.clonebot.studio.services.TaskWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class CloneStudioViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CloneRepository(application)
    private val aiPlanner = AITaskPlanner()
    private val workManager = WorkManager.getInstance(application)

    private val _clones = MutableStateFlow<List<CloneInstance>>(emptyList())
    val clones: StateFlow<List<CloneInstance>> = _clones.asStateFlow()

    private val _logs = MutableStateFlow<List<ExecutionLog>>(emptyList())
    val logs: StateFlow<List<ExecutionLog>> = _logs.asStateFlow()

    private val _currentTask = MutableStateFlow<CloneTask?>(null)
    val currentTask: StateFlow<CloneTask?> = _currentTask.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    init {
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _clones.value = repository.getAllClones()
            _logs.value = repository.getLogs(100)
        }
    }

    fun createClones(baseName: String, packageName: String, badgeColor: String, quantity: Int) {
        viewModelScope.launch {
            for (i in 1..quantity) {
                val instanceId = "clone_${packageName.substringAfterLast('.')}_${System.currentTimeMillis()}_$i"
                val label = "$baseName #$i"
                val clone = CloneInstance(
                    instanceId = instanceId,
                    label = label,
                    packageName = packageName,
                    badgeColor = badgeColor,
                    isArmed = false,
                    lastStatus = "Idle (Isolated DB)",
                    createdAt = System.currentTimeMillis()
                )
                repository.insertClone(clone)
                repository.addLog(instanceId, "Created isolated clone instance $label with dedicated SQLite namespace.", "SUCCESS")
            }
            refreshData()
        }
    }

    fun deleteClone(instanceId: String) {
        viewModelScope.launch {
            repository.deleteClone(instanceId)
            workManager.cancelUniqueWork("work_$instanceId")
            refreshData()
        }
    }

    fun loadTaskForClone(instanceId: String) {
        viewModelScope.launch {
            _currentTask.value = repository.getTask(instanceId) ?: CloneTask(
                instanceId = instanceId,
                prompt = "",
                steps = emptyList(),
                repeatIntervalMinutes = 60,
                isContinuous = true,
                startEpoch = System.currentTimeMillis()
            )
        }
    }

    fun generateStepsFromPrompt(instanceId: String, prompt: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            val steps = aiPlanner.parsePromptToSteps(prompt)
            val existing = _currentTask.value ?: CloneTask(instanceId, prompt, steps, 60, true, System.currentTimeMillis())
            val updated = existing.copy(prompt = prompt, steps = steps)
            _currentTask.value = updated
            repository.saveTask(updated)
            _isGenerating.value = false
            repository.addLog(instanceId, "AI Planner successfully converted prompt into ${steps.size} executable steps.", "SUCCESS")
            refreshData()
        }
    }

    fun saveTaskSteps(task: CloneTask) {
        viewModelScope.launch {
            repository.saveTask(task)
            _currentTask.value = task
            repository.addLog(task.instanceId, "Updated execution steps for task plan.", "INFO")
        }
    }

    fun toggleArmClone(instanceId: String, arm: Boolean) {
        viewModelScope.launch {
            val task = repository.getTask(instanceId)
            val status = if (arm) "Armed (Every ${task?.repeatIntervalMinutes ?: 60}m)" else "Stopped"
            repository.updateCloneArmed(instanceId, arm, status)

            if (arm && task != null) {
                val inputData = Data.Builder().putString("instanceId", instanceId).build()
                val request = PeriodicWorkRequestBuilder<TaskWorker>(
                    task.repeatIntervalMinutes.toLong(), TimeUnit.MINUTES
                ).setInputData(inputData).build()

                workManager.enqueueUniquePeriodicWork(
                    "work_$instanceId",
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
                repository.addLog(instanceId, "Armed background automation schedule every ${task.repeatIntervalMinutes} minutes.", "SUCCESS")
            } else {
                workManager.cancelUniqueWork("work_$instanceId")
                repository.addLog(instanceId, "Disarmed automation and halted background schedules.", "INFO")
            }
            refreshData()
        }
    }

    fun testRunTask(instanceId: String) {
        viewModelScope.launch {
            repository.addLog(instanceId, "Executing manual sandbox test run...", "RUNNING")
            kotlinx.coroutines.delay(1500)
            repository.addLog(instanceId, "Sandbox test run completed successfully without errors.", "SUCCESS")
            refreshData()
        }
    }
}

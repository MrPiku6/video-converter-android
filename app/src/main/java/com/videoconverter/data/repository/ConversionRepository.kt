package com.videoconverter.data.repository

import android.content.Context
import com.videoconverter.data.local.AppDatabase
import com.videoconverter.data.local.entity.HistoryEntity
import com.videoconverter.data.model.ConversionStatus
import com.videoconverter.data.model.ConversionTask
import com.videoconverter.engine.ConversionEngine
import com.videoconverter.service.ConversionForegroundService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedQueue

class ConversionRepository(
    private val context: Context,
    private val database: AppDatabase
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _activeTask = MutableStateFlow<ConversionTask?>(null)
    val activeTask: StateFlow<ConversionTask?> = _activeTask.asStateFlow()

    private val _queue = MutableStateFlow<List<ConversionTask>>(emptyList())
    val queue: StateFlow<List<ConversionTask>> = _queue.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _batchTotalCount = MutableStateFlow(0)
    val batchTotalCount: StateFlow<Int> = _batchTotalCount.asStateFlow()

    private val _batchCurrentIndex = MutableStateFlow(0)
    val batchCurrentIndex: StateFlow<Int> = _batchCurrentIndex.asStateFlow()

    private val _batchSuccessCount = MutableStateFlow(0)
    val batchSuccessCount: StateFlow<Int> = _batchSuccessCount.asStateFlow()

    private val taskQueue = ConcurrentLinkedQueue<ConversionTask>()

    val historyFlow: Flow<List<HistoryEntity>> = database.historyDao().getAllHistory()
    fun getRecentHistory(limit: Int): Flow<List<HistoryEntity>> = database.historyDao().getRecentHistory(limit)

    fun startConversion(task: ConversionTask) {
        enqueueTasks(listOf(task))
    }

    fun enqueueTasks(tasks: List<ConversionTask>) {
        if (tasks.isEmpty()) return
        taskQueue.addAll(tasks)
        updateQueueState()
        val total = taskQueue.size + (if (_isProcessing.value) 1 else 0)
        _batchTotalCount.value = total
        if (!_isProcessing.value && _activeTask.value?.status != ConversionStatus.RUNNING) {
            _batchCurrentIndex.value = 0
            _batchSuccessCount.value = 0
            processNextInQueue()
        }
    }

    private fun processNextInQueue() {
        val nextTask = taskQueue.poll()
        updateQueueState()
        if (nextTask == null) {
            _isProcessing.value = false
            ConversionForegroundService.stopService(context)
            return
        }

        _isProcessing.value = true
        _batchCurrentIndex.value = _batchCurrentIndex.value + 1
        ConversionForegroundService.startService(context, nextTask.inputFileName)
        scope.launch {
            try {
                _activeTask.value = nextTask.copy(status = ConversionStatus.RUNNING)
                val completedTask = ConversionEngine.runConversion(
                    context = context,
                    task = nextTask,
                    onProgressUpdate = { updated ->
                        _activeTask.value = updated
                        ConversionForegroundService.updateProgress(
                            context = context,
                            fileName = updated.inputFileName,
                            progress = updated.progressPercentage,
                            remainingSeconds = updated.remainingSeconds
                        )
                    }
                )
                _activeTask.value = completedTask
                if (completedTask.status == ConversionStatus.COMPLETED) {
                    _batchSuccessCount.value = _batchSuccessCount.value + 1
                }
            } catch (t: Throwable) {
                android.util.Log.e("ConversionRepository", "Error during conversion: ${t.message}", t)
                _activeTask.value = nextTask.copy(
                    status = ConversionStatus.FAILED,
                    errorMessage = t.localizedMessage ?: t.message ?: "Conversion failed",
                    currentOperation = "Failed"
                )
            } finally {
                if (taskQueue.isEmpty()) {
                    _isProcessing.value = false
                    ConversionForegroundService.stopService(context)
                } else {
                    processNextInQueue()
                }
            }
        }
    }

    private fun updateQueueState() {
        _queue.value = taskQueue.toList()
    }

    fun cancelActiveTask() {
        ConversionEngine.cancel()
        _activeTask.value?.let { current ->
            _activeTask.value = current.copy(
                status = ConversionStatus.CANCELLED,
                currentOperation = "Cancelled"
            )
        }
        if (_batchTotalCount.value > 1) {
            _batchTotalCount.value = _batchTotalCount.value - 1
        }
        if (taskQueue.isEmpty()) {
            _isProcessing.value = false
            ConversionForegroundService.stopService(context)
        }
    }

    fun cancelAll() {
        ConversionEngine.cancel()
        taskQueue.clear()
        updateQueueState()
        _isProcessing.value = false
        _batchTotalCount.value = 0
        _activeTask.value?.let { current ->
            _activeTask.value = current.copy(
                status = ConversionStatus.CANCELLED,
                currentOperation = "Cancelled"
            )
        }
        ConversionForegroundService.stopService(context)
    }

    fun cancelActiveConversion() {
        cancelAll()
    }

    fun removeFromQueue(taskId: String) {
        var removed = false
        val iterator = taskQueue.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().id == taskId) {
                iterator.remove()
                removed = true
                break
            }
        }
        if (removed) {
            updateQueueState()
            if (_batchTotalCount.value > 1) {
                _batchTotalCount.value = _batchTotalCount.value - 1
            }
        }
    }

    suspend fun deleteHistoryItem(item: HistoryEntity) {
        database.historyDao().deleteHistory(item)
    }

    suspend fun clearHistory() {
        database.historyDao().clearAll()
    }

    companion object {
        @Volatile
        private var INSTANCE: ConversionRepository? = null

        fun getInstance(context: Context): ConversionRepository {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getInstance(context)
                val repo = ConversionRepository(context.applicationContext, db)
                INSTANCE = repo
                repo
            }
        }
    }
}

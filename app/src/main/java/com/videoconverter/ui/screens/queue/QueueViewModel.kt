package com.videoconverter.ui.screens.queue

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.videoconverter.data.model.ConversionTask
import com.videoconverter.data.repository.ConversionRepository
import kotlinx.coroutines.flow.StateFlow

class QueueViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ConversionRepository.getInstance(application)

    val activeTask: StateFlow<ConversionTask?> = repository.activeTask
    val queuedTasks: StateFlow<List<ConversionTask>> = repository.queue

    fun cancelActiveTask() {
        repository.cancelActiveTask()
    }

    fun removeQueuedTask(taskId: String) {
        repository.removeFromQueue(taskId)
    }
}

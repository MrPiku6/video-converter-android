package com.videoconverter.ui.screens.progress

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.videoconverter.data.model.ConversionStatus
import com.videoconverter.data.model.ConversionTask
import com.videoconverter.data.repository.ConversionRepository
import kotlinx.coroutines.flow.StateFlow

class ConversionProgressViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ConversionRepository.getInstance(application)
    val activeTask: StateFlow<ConversionTask?> = repository.activeTask
    val queuedTasks: StateFlow<List<ConversionTask>> = repository.queue
    val isProcessing: StateFlow<Boolean> = repository.isProcessing
    val batchTotalCount: StateFlow<Int> = repository.batchTotalCount
    val batchCurrentIndex: StateFlow<Int> = repository.batchCurrentIndex

    fun cancelConversion() {
        repository.cancelActiveConversion()
    }
}

package com.videoconverter.ui.screens.completed

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.videoconverter.data.model.ConversionTask
import com.videoconverter.data.repository.ConversionRepository
import kotlinx.coroutines.flow.StateFlow

class ConversionCompletedViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ConversionRepository.getInstance(application)
    val completedTask: StateFlow<ConversionTask?> = repository.activeTask
    val batchTotalCount: StateFlow<Int> = repository.batchTotalCount
    val batchSuccessCount: StateFlow<Int> = repository.batchSuccessCount
}

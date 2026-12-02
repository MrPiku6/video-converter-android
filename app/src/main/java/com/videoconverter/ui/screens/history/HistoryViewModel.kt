package com.videoconverter.ui.screens.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.videoconverter.data.local.entity.HistoryEntity
import com.videoconverter.data.repository.ConversionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HistoryFilter {
    ALL,
    COMPLETED,
    PROCESSING,
    FAILED
}

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ConversionRepository.getInstance(application)

    private val _selectedFilter = MutableStateFlow(HistoryFilter.ALL)
    val selectedFilter: StateFlow<HistoryFilter> = _selectedFilter.asStateFlow()

    val historyItems: StateFlow<List<HistoryEntity>> = repository.historyFlow
        .combine(_selectedFilter) { list, filter ->
            when (filter) {
                HistoryFilter.ALL -> list
                HistoryFilter.COMPLETED -> list.filter { it.status == "COMPLETED" }
                HistoryFilter.PROCESSING -> list.filter { it.status == "PROCESSING" }
                HistoryFilter.FAILED -> list.filter { it.status == "FAILED" || it.status == "CANCELLED" }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setFilter(filter: HistoryFilter) {
        _selectedFilter.value = filter
    }

    fun deleteItem(item: HistoryEntity) {
        viewModelScope.launch {
            repository.deleteHistoryItem(item)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}

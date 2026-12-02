package com.videoconverter.ui.screens.selectvideo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.videoconverter.data.model.VideoFolder
import com.videoconverter.data.model.VideoItem
import com.videoconverter.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SelectFilter {
    ALL,
    AUDIOS,
    VIDEOS,
    FOLDERS
}

class SelectVideoViewModel(application: Application) : AndroidViewModel(application) {

    private val mediaRepository = MediaRepository(application)

    private val _allVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    val allVideos: StateFlow<List<VideoItem>> = _allVideos.asStateFlow()

    private val _allAudios = MutableStateFlow<List<VideoItem>>(emptyList())
    val allAudios: StateFlow<List<VideoItem>> = _allAudios.asStateFlow()

    private val _folders = MutableStateFlow<List<VideoFolder>>(emptyList())
    val folders: StateFlow<List<VideoFolder>> = _folders.asStateFlow()

    private val _selectedFilter = MutableStateFlow(SelectFilter.ALL)
    val selectedFilter: StateFlow<SelectFilter> = _selectedFilter.asStateFlow()

    private val _selectedFolderId = MutableStateFlow<String?>(null)
    val selectedFolderId: StateFlow<String?> = _selectedFolderId.asStateFlow()

    private val _selectedVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    val selectedVideos: StateFlow<List<VideoItem>> = _selectedVideos.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadMedia(isAudioPreferredMode: Boolean = false) {
        viewModelScope.launch {
            _isLoading.value = true
            val videos = mediaRepository.getAllVideos()
            val audios = if (isAudioPreferredMode) mediaRepository.getAllAudios() else emptyList()
            _allVideos.value = videos
            _allAudios.value = audios
            val combined = if (isAudioPreferredMode) audios + videos else videos
            _folders.value = mediaRepository.getVideoFolders(combined)
            if (isAudioPreferredMode && audios.isNotEmpty() && _selectedFilter.value == SelectFilter.ALL) {
                _selectedFilter.value = SelectFilter.AUDIOS
            }
            _isLoading.value = false
        }
    }

    fun loadVideos() {
        loadMedia(isAudioPreferredMode = false)
    }

    fun setFilter(filter: SelectFilter) {
        _selectedFilter.value = filter
        if (filter != SelectFilter.FOLDERS) {
            _selectedFolderId.value = null
        }
    }

    fun selectFolder(folderId: String) {
        _selectedFolderId.value = folderId
        _selectedFilter.value = if (folderId.startsWith("audio_")) SelectFilter.AUDIOS else SelectFilter.VIDEOS
    }

    fun toggleVideoSelection(video: VideoItem, isMultiSelectMode: Boolean = true) {
        val current = _selectedVideos.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.uri == video.uri && it.id == video.id }
        if (existingIdx >= 0) {
            current.removeAt(existingIdx)
        } else {
            if (!isMultiSelectMode) {
                current.clear()
            }
            current.add(video)
        }
        _selectedVideos.value = current
    }

    fun addVideosFromUri(videos: List<VideoItem>, isMultiSelectMode: Boolean = true) {
        val current = if (isMultiSelectMode) _selectedVideos.value.toMutableList() else mutableListOf()
        videos.forEach { item ->
            if (current.none { it.uri == item.uri }) {
                current.add(item)
            }
        }
        _selectedVideos.value = current
    }

    fun clearSelection() {
        _selectedVideos.value = emptyList()
    }
}

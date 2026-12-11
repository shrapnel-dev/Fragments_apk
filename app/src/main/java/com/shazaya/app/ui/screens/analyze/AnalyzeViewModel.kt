package com.shazaya.app.ui.screens.analyze

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shazaya.app.core.AppResult
import com.shazaya.app.data.local.db.entity.DownloadEntity
import com.shazaya.app.data.remote.Format
import com.shazaya.app.data.remote.MediaInfo
import com.shazaya.app.data.repo.DownloadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnalyzeViewModel @Inject constructor(
    private val downloadRepository: DownloadRepository
) : ViewModel() {

    sealed class UiState {
        data object Loading : UiState()
        data class Ready(val info: MediaInfo) : UiState()
        data class Failed(val message: String) : UiState()
    }

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val _selectedFormat = MutableStateFlow<Format?>(null)
    val selectedFormat: StateFlow<Format?> = _selectedFormat.asStateFlow()

    private val _audioOnly = MutableStateFlow(false)
    val audioOnly: StateFlow<Boolean> = _audioOnly.asStateFlow()

    private val _withSubtitles = MutableStateFlow(false)
    val withSubtitles: StateFlow<Boolean> = _withSubtitles.asStateFlow()

    private val _starting = MutableStateFlow(false)
    val starting: StateFlow<Boolean> = _starting.asStateFlow()

    private val _started = MutableStateFlow(false)
    val started: StateFlow<Boolean> = _started.asStateFlow()

    fun analyze(url: String) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            when (val result = downloadRepository.analyze(url)) {
                is AppResult.Success -> {
                    val info = result.data
                    if (info.formats.isEmpty() && info.title.isBlank()) {
                        _state.value = UiState.Failed("analysis_failed")
                    } else {
                        _selectedFormat.value = bestVideoFormat(info)
                        _state.value = UiState.Ready(info)
                    }
                }
                is AppResult.Error -> _state.value = UiState.Failed(result.message)
                is AppResult.Loading -> Unit
            }
        }
    }

    fun selectFormat(format: Format) {
        _selectedFormat.value = format
    }

    fun setAudioOnly(enabled: Boolean) {
        _audioOnly.value = enabled
        if (enabled) {
            val info = (_state.value as? UiState.Ready)?.info
            info?.let { _selectedFormat.value = bestAudioFormat(it) }
        }
    }

    fun setWithSubtitles(enabled: Boolean) {
        _withSubtitles.value = enabled
    }

    fun startDownload(url: String) {
        val info = (_state.value as? UiState.Ready)?.info ?: return
        val format = _selectedFormat.value ?: return
        if (_starting.value) return
        _starting.value = true
        viewModelScope.launch {
            val entity = DownloadEntity(
                url = url,
                title = info.title,
                formatId = if (_audioOnly.value) "bestaudio" else format.id,
                formatLabel = format.label,
                ext = format.ext,
                isAudioOnly = _audioOnly.value,
                mediaType = if (_audioOnly.value) "audio" else "video",
                destination = downloadRepository.downloadsDir().absolutePath,
                thumbnail = info.thumbnail,
                subtitleUrl = if (_withSubtitles.value) {
                    info.subtitleTracks.firstOrNull()?.url ?: ""
                } else ""
            )
            downloadRepository.enqueue(entity)
            _started.value = true
        }
    }

    private fun bestVideoFormat(info: MediaInfo): Format? =
        info.formats.filter { !it.isAudioOnly }
            .maxByOrNull { it.height ?: 0 }
            ?: info.formats.firstOrNull()

    private fun bestAudioFormat(info: MediaInfo): Format? =
        info.formats.filter { it.isAudioOnly }
            .maxByOrNull { (it.tbr ?: 0.0) }
            ?: info.formats.firstOrNull()
}

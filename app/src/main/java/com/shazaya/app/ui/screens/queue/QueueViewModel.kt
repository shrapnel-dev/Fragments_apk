package com.shazaya.app.ui.screens.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shazaya.app.data.local.db.entity.DownloadEntity
import com.shazaya.app.data.repo.DownloadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QueueViewModel @Inject constructor(
    private val downloadRepository: DownloadRepository
) : ViewModel() {

    val downloads: StateFlow<List<DownloadEntity>> = downloadRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun pause(id: Long) = downloadRepository.pause(id)

    fun resume(id: Long) = downloadRepository.resume(id)

    fun cancel(id: Long) = downloadRepository.cancel(id)

    fun retry(id: Long) = downloadRepository.retry(id)

    fun delete(id: Long) = viewModelScope.launch { downloadRepository.delete(id) }
}

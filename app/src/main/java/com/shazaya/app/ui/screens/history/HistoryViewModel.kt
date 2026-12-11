package com.shazaya.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shazaya.app.data.local.db.entity.HistoryEntity
import com.shazaya.app.data.repo.HistoryRepository
import com.shazaya.app.data.repo.VaultRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val vaultRepository: VaultRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _type = MutableStateFlow("")
    val type: StateFlow<String> = _type.asStateFlow()

    val items: StateFlow<List<HistoryEntity>> =
        combine(_query, _type) { q, t -> q to t }
            .flatMapLatest { (q, t) ->
                historyRepository.search(q, t)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setQuery(query: String) {
        _query.value = query
    }

    fun setType(type: String) {
        _type.value = type
    }

    fun delete(id: Long) = viewModelScope.launch {
        historyRepository.delete(id)
    }

    fun clearAll() = viewModelScope.launch {
        historyRepository.clearAll()
    }

    fun moveToVault(id: Long, onDone: (Boolean) -> Unit) = viewModelScope.launch {
        val item = historyRepository.get(id)
        if (item == null) {
            onDone(false)
            return@launch
        }
        val file = File(item.filePath)
        if (!file.exists()) {
            onDone(false)
            return@launch
        }
        val result = vaultRepository.addToVault(file, file.name, item.mediaType)
        if (result != null) {
            historyRepository.deleteOnlyEntry(id)
        }
        onDone(result != null)
    }
}

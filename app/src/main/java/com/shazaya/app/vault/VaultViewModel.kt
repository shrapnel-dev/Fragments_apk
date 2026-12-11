package com.shazaya.app.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shazaya.app.data.local.db.entity.VaultEntity
import com.shazaya.app.data.prefs.VaultPrefs
import com.shazaya.app.data.repo.VaultRepository
import com.shazaya.app.util.FileUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class VaultViewModel @Inject constructor(
    private val vaultRepository: VaultRepository,
    val vaultPrefs: VaultPrefs
) : ViewModel() {

    val items: StateFlow<List<VaultEntity>> = vaultRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _importResult = MutableStateFlow<Boolean?>(null)
    val importResult: StateFlow<Boolean?> = _importResult.asStateFlow()

    fun importFile(source: File, mediaType: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = vaultRepository.addToVault(source, source.name, mediaType)
            _importResult.value = result != null
        }
    }

    fun export(id: Long, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            onDone(vaultRepository.exportToDownloads(id) != null)
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { vaultRepository.delete(id) }
    }

    fun deleteImported(source: File) {
        FileUtils.deleteQuietly(source)
    }

    fun clearImportResult() {
        _importResult.value = null
    }
}

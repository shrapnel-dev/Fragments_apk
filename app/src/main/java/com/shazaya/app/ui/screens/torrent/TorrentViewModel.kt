package com.shazaya.app.ui.screens.torrent

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shazaya.app.data.remote.TorrentEngine
import com.shazaya.app.util.FileUtils
import com.shazaya.app.util.FormatUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class TorrentViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val torrentEngine: TorrentEngine
) : ViewModel() {

    private val _state = MutableStateFlow<TorrentEngine.TorrentState?>(null)
    val state: StateFlow<TorrentEngine.TorrentState?> = _state.asStateFlow()

    private var saveDir: File = FileUtils.downloadsDir(context)

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (torrentEngine.isStarted()) {
                    val newest = saveDir.listFiles()
                        ?.filter { it.isFile && it.extension != "torrent" }
                        ?.maxByOrNull { it.lastModified() }
                    newest?.let { file ->
                        _state.value = TorrentEngine.TorrentState(
                            name = file.name,
                            progressPercent = 0,
                            downloadRateBps = torrentEngine.currentStats()?.downloadPayloadRate() ?: 0,
                            finished = false
                        )
                    }
                }
            }
        }
    }

    fun addMagnet(magnet: String) {
        if (magnet.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            torrentEngine.start()
            torrentEngine.addMagnet(magnet.trim(), saveDir)
        }
    }

    fun addTorrentFile(file: File, dir: File) {
        viewModelScope.launch(Dispatchers.IO) {
            torrentEngine.start()
            torrentEngine.addTorrentFile(file, dir)
        }
    }

    fun pauseAll() = torrentEngine.pauseAll()

    fun resumeAll() = torrentEngine.resumeAll()

    fun formatSpeed(bytesPerSecond: Long): String = FormatUtils.formatSpeed(bytesPerSecond)

    override fun onCleared() {
        torrentEngine.stop()
        super.onCleared()
    }
}

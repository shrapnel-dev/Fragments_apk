package com.shazaya.app.data.remote

import org.libtorrent4j.SessionManager
import org.libtorrent4j.SessionStats
import org.libtorrent4j.TorrentInfo
import org.libtorrent4j.alerts.AddTorrentAlert
import org.libtorrent4j.alerts.Alert
import org.libtorrent4j.alerts.AlertType
import org.libtorrent4j.alerts.MetadataAlert
import org.libtorrent4j.alerts.TorrentFinishedAlert
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TorrentEngine @Inject constructor() {

    data class TorrentState(
        val name: String,
        val progressPercent: Int,
        val downloadRateBps: Long,
        val finished: Boolean
    )

    var onFinished: ((String) -> Unit)? = null

    private val sessionManager = SessionManager()
    private var started = false

    fun start() {
        if (sessionManager.isRunning) return
        sessionManager.addListener { alert: Alert<*> ->
            when (alert.type()) {
                AlertType.TORRENT_FINISHED -> {
                    val finished = alert as TorrentFinishedAlert
                    onFinished?.invoke(finished.torrentName())
                }
                else -> Unit
            }
        }
        sessionManager.start()
        started = true
    }

    fun stop() {
        if (sessionManager.isRunning) {
            sessionManager.stop()
        }
        started = false
    }

    fun isStarted(): Boolean = started && sessionManager.isRunning

    fun addMagnet(magnet: String, saveDir: File): Boolean {
        ensureStarted()
        return try {
            val params = org.libtorrent4j.AddTorrentParams.parseMagnetUri(magnet)
            params.savePath(saveDir.absolutePath)
            sessionManager.asyncAddTorrent(params)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun addTorrentFile(file: File, saveDir: File): Boolean {
        ensureStarted()
        return try {
            val info = TorrentInfo(file)
            sessionManager.download(info, saveDir)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun pauseAll() {
        try {
            sessionManager.pause()
        } catch (_: Exception) {
        }
    }

    fun resumeAll() {
        try {
            sessionManager.resume()
        } catch (_: Exception) {
        }
    }

    fun currentStats(): SessionStats? = try {
        if (sessionManager.isRunning) sessionManager.stats() else null
    } catch (_: Exception) {
        null
    }

    fun waitForMetadata(magnet: String, saveDir: File, timeoutSeconds: Int = 30): TorrentInfo? {
        ensureStarted()
        val latch = CountDownLatch(1)
        var info: TorrentInfo? = null
        val listener = object : org.libtorrent4j.alerts.AlertListener {
            override fun alert(alert: Alert<*>) {
                if (alert is MetadataAlert) {
                    info = alert.torrentInfo()
                    latch.countDown()
                }
            }

            override fun types(): IntArray = intArrayOf(AlertType.METADATA.swig())
        }
        sessionManager.addListener(listener)
        addMagnet(magnet, saveDir)
        try {
            latch.await(timeoutSeconds.toLong(), TimeUnit.SECONDS)
        } catch (_: InterruptedException) {
        }
        sessionManager.removeListener(listener)
        return info
    }

    private fun ensureStarted() {
        if (!sessionManager.isRunning) {
            sessionManager.start()
            started = true
        }
    }

    fun stateFor(name: String, totalBytes: Long, downloadedBytes: Long): TorrentState =
        TorrentState(
            name = name,
            progressPercent = if (totalBytes > 0) (downloadedBytes * 100 / totalBytes).toInt() else 0,
            downloadRateBps = currentStats()?.downloadPayloadRate() ?: 0,
            finished = totalBytes in 1..downloadedBytes
        )

    fun addTorrentAlertName(alert: AddTorrentAlert): String = alert.torrentName()
}

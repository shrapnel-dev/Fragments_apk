package com.shazaya.app.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import androidx.work.ForegroundInfo
import com.shazaya.app.MainActivity
import com.shazaya.app.R
import com.shazaya.app.core.Constants
import kotlinx.coroutines.launch

class ShazayaDownloadService : LifecycleService() {

    private var notificationId = Constants.NOTIFICATION_DOWNLOAD_ID

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        when (intent?.action) {
            ACTION_START -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: getString(R.string.downloading)
                startAsForeground(title, 0)
            }
            ACTION_UPDATE -> {
                val title = intent?.getStringExtra(EXTRA_TITLE) ?: getString(R.string.downloading)
                val progress = intent?.getIntExtra(EXTRA_PROGRESS, 0) ?: 0
                updateNotification(title, progress)
            }
            ACTION_STOP -> {
                stopForegroundCompat()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startAsForeground(title: String, progress: Int) {
        ServiceCompat.startForeground(
            this,
            notificationId,
            buildNotification(title, progress, ongoing = true),
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
    }

    private fun updateNotification(title: String, progress: Int) {
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(notificationId, buildNotification(title, progress, ongoing = true))
    }

    private fun stopForegroundCompat() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    private fun buildNotification(title: String, progress: Int, ongoing: Boolean): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancelIntent = PendingIntent.getBroadcast(
            this,
            1,
            Intent(this, DownloadActionReceiver::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, Constants.CHANNEL_DOWNLOADS)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(
                if (progress in 1..99) "$progress%" else getString(R.string.downloading)
            )
            .setProgress(100, progress, progress == 0)
            .setOngoing(ongoing)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentIntent)
            .addAction(0, getString(R.string.cancel), cancelIntent)
            .build()
    }

    companion object {
        const val ACTION_START = "com.shazaya.app.action.DOWNLOAD_START"
        const val ACTION_UPDATE = "com.shazaya.app.action.DOWNLOAD_UPDATE"
        const val ACTION_STOP = "com.shazaya.app.action.DOWNLOAD_STOP"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_PROGRESS = "extra_progress"

        fun start(context: Context, title: String) {
            val intent = Intent(context, ShazayaDownloadService::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_TITLE, title)
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }

        fun update(context: Context, title: String, progress: Int) {
            val intent = Intent(context, ShazayaDownloadService::class.java)
                .setAction(ACTION_UPDATE)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_PROGRESS, progress)
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, ShazayaDownloadService::class.java).setAction(ACTION_STOP)
            )
        }

        fun foregroundInfo(context: Context, title: String): ForegroundInfo {
            val contentIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, Constants.CHANNEL_DOWNLOADS)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(title)
                .setContentText(context.getString(R.string.downloading))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(contentIntent)
                .setProgress(100, 0, true)
                .build()
            return ForegroundInfo(
                Constants.NOTIFICATION_DOWNLOAD_ID,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        }
    }
}

class DownloadActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ShazayaDownloadService.ACTION_STOP) {
            ShazayaDownloadService.stop(context)
        }
    }
}

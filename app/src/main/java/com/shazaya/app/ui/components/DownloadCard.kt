package com.shazaya.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shazaya.app.R
import com.shazaya.app.data.local.db.entity.DownloadEntity
import com.shazaya.app.util.FormatUtils

@Composable
fun DownloadCard(
    download: DownloadEntity,
    onPause: (Long) -> Unit,
    onResume: (Long) -> Unit,
    onCancel: (Long) -> Unit,
    onRetry: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = download.title.ifBlank { download.url },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { download.progressPercent / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${download.progressPercent}%",
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = FormatUtils.formatSize(download.downloadedBytes) +
                            " / " + FormatUtils.formatSize(download.totalBytes),
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (download.status == DownloadEntity.STATUS_RUNNING) {
                        Text(
                            text = stringResource(R.string.status_running),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row {
                    when (download.status) {
                        DownloadEntity.STATUS_RUNNING -> {
                            ActionIcon(Icons.Filled.Pause, R.string.pause) { onPause(download.id) }
                            ActionIcon(Icons.Filled.Cancel, R.string.cancel) { onCancel(download.id) }
                        }
                        DownloadEntity.STATUS_PAUSED,
                        DownloadEntity.STATUS_FAILED,
                        DownloadEntity.STATUS_CANCELLED -> {
                            ActionIcon(Icons.Filled.PlayArrow, R.string.resume) { onResume(download.id) }
                            ActionIcon(Icons.Filled.Refresh, R.string.retry) { onRetry(download.id) }
                            ActionIcon(Icons.Filled.Delete, R.string.delete) { onDelete(download.id) }
                        }
                        DownloadEntity.STATUS_COMPLETED -> {
                            ActionIcon(Icons.Filled.Delete, R.string.delete) { onDelete(download.id) }
                        }
                        else -> {
                            ActionIcon(Icons.Filled.Cancel, R.string.cancel) { onCancel(download.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    labelRes: Int,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = stringResource(labelRes), Modifier.size(20.dp))
    }
}

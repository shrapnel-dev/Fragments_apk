package com.shazaya.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shazaya.app.data.remote.Format
import com.shazaya.app.util.FormatUtils

@Composable
fun QualityPicker(
    formats: List<Format>,
    selectedId: String,
    durationSeconds: Long,
    onSelect: (Format) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        formats.forEach { format ->
            val label = FormatFactoryLabel.of(format)
            val estimated = format.effectiveSize
                ?: (format.height?.let { FormatUtils.estimateSizeForResolution(it, durationSeconds) } ?: 0)
            val sizeText = if (estimated > 0) FormatUtils.formatSize(estimated) else ""
            FilterChip(
                selected = format.id == selectedId,
                onClick = { onSelect(format) },
                label = {
                    Text(if (sizeText.isBlank()) label else "$label · $sizeText")
                }
            )
        }
    }
}

private object FormatFactoryLabel {
    fun of(format: Format): String = when {
        format.height != null && format.height >= 2160 -> "4K"
        format.height != null && format.height >= 1440 -> "1440p"
        format.height != null -> "${format.height}p"
        format.isAudioOnly -> format.ext.uppercase()
        else -> format.label.ifBlank { format.ext.uppercase() }
    }
}

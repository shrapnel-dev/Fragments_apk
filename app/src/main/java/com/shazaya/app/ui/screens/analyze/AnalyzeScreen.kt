package com.shazaya.app.ui.screens.analyze

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Globe
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.shazaya.app.R
import com.shazaya.app.core.copyToClipboard
import com.shazaya.app.ui.components.EmptyState
import com.shazaya.app.ui.components.QualityPicker
import com.shazaya.app.ui.components.ShazayaTopBar
import com.shazaya.app.util.FormatUtils

@Composable
fun AnalyzeScreen(
    url: String,
    onBack: () -> Unit,
    onOpenBrowser: () -> Unit,
    onPlayFile: (String) -> Unit,
    viewModel: AnalyzeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selectedFormat by viewModel.selectedFormat.collectAsStateWithLifecycle()
    val audioOnly by viewModel.audioOnly.collectAsStateWithLifecycle()
    val withSubtitles by viewModel.withSubtitles.collectAsStateWithLifecycle()
    val started by viewModel.started.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(url) {
        if (url.isNotBlank()) viewModel.analyze(url)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ShazayaTopBar(title = stringResource(R.string.analyze_button), onBack = onBack)

        when (val current = state) {
            is AnalyzeViewModel.UiState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is AnalyzeViewModel.UiState.Failed -> {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EmptyState(
                        icon = Icons.Filled.Globe,
                        message = stringResource(R.string.analysis_failed)
                    )
                    OutlinedButton(onClick = onOpenBrowser) {
                        Icon(Icons.Filled.Globe, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.open_private_browser))
                    }
                }
            }
            is AnalyzeViewModel.UiState.Ready -> {
                val info = current.info
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            if (info.thumbnail.isNotBlank()) {
                                AsyncImage(
                                    model = info.thumbnail,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    info.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = listOfNotNull(
                                        if (info.durationSeconds > 0) FormatUtils.formatDuration(info.durationSeconds) else null,
                                        info.uploader.ifBlank { null },
                                        info.extractor.ifBlank { null }
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.audio_only),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Switch(checked = audioOnly, onCheckedChange = viewModel::setAudioOnly)
                    }

                    if (info.subtitleTracks.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.subtitles),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Switch(checked = withSubtitles, onCheckedChange = viewModel::setWithSubtitles)
                        }
                    }

                    Text(
                        stringResource(R.string.default_quality),
                        style = MaterialTheme.typography.titleSmall
                    )
                    QualityPicker(
                        formats = info.formats.filter { if (audioOnly) it.isAudioOnly else !it.isAudioOnly },
                        selectedId = selectedFormat?.id ?: "",
                        durationSeconds = info.durationSeconds,
                        onSelect = viewModel::selectFormat
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { viewModel.startDownload(url) },
                            modifier = Modifier.weight(2f).height(52.dp),
                            enabled = selectedFormat != null
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.start_download))
                        }
                        OutlinedButton(
                            onClick = {
                                val shareIntent = android.content.Intent(
                                    android.content.Intent.ACTION_SEND
                                ).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, url)
                                }
                                context.startActivity(
                                    android.content.Intent.createChooser(shareIntent, null)
                                )
                            },
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.share))
                        }
                        OutlinedButton(
                            onClick = { context.copyToClipboard(url) },
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.copy_link))
                        }
                    }

                    if (started) {
                        Text(
                            text = stringResource(R.string.downloading),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

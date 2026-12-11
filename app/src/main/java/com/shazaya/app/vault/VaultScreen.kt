package com.shazaya.app.vault

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shazaya.app.R
import com.shazaya.app.ui.components.EmptyState
import com.shazaya.app.ui.components.ShazayaTopBar
import com.shazaya.app.util.FormatUtils
import java.io.File

@Composable
fun VaultScreen(
    onBack: () -> Unit,
    onPlayFile: (String) -> Unit,
    viewModel: VaultViewModel = hiltViewModel()
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            try {
                val temp = File(context.cacheDir, "vault_import_${System.currentTimeMillis()}")
                context.contentResolver.openInputStream(it)?.use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
                viewModel.importFile(temp, guessMediaType(temp.name))
            } catch (_: Exception) {
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ShazayaTopBar(title = stringResource(R.string.vault), onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            androidx.compose.material3.OutlinedButton(
                onClick = { filePicker.launch(arrayOf("*/*")) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.FileCopy, contentDescription = null)
                Text(stringResource(R.string.move_to_vault))
            }
        }

        if (items.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.Lock,
                message = stringResource(R.string.vault_empty)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                item.originalName,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                item.mediaType + " · " + FormatUtils.formatSize(item.sizeBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                IconButton(onClick = {
                                    viewModel.export(item.id) { }
                                }) {
                                    Icon(
                                        Icons.Filled.Download,
                                        contentDescription = stringResource(R.string.export)
                                    )
                                }
                                IconButton(onClick = { viewModel.delete(item.id) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = stringResource(R.string.delete)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun guessMediaType(name: String): String {
    val ext = name.substringAfterLast('.', "").lowercase()
    return when (ext) {
        "mp4", "webm", "mkv", "avi", "mov" -> "video"
        "mp3", "m4a", "aac", "ogg", "flac", "wav" -> "audio"
        "jpg", "jpeg", "png", "gif", "webp" -> "image"
        "pdf", "doc", "docx", "txt", "epub" -> "document"
        else -> "other"
    }
}

package com.shazaya.app.ui.screens.queue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shazaya.app.R
import com.shazaya.app.ui.components.DownloadCard
import com.shazaya.app.ui.components.EmptyState
import com.shazaya.app.ui.components.ShazayaTopBar

@Composable
fun QueueScreen(
    onBack: () -> Unit,
    onPlayFile: (String) -> Unit,
    viewModel: QueueViewModel = hiltViewModel()
) {
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        ShazayaTopBar(title = stringResource(R.string.queue), onBack = onBack)

        if (downloads.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.DownloadDone,
                message = stringResource(R.string.no_active_downloads)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(downloads, key = { it.id }) { download ->
                    DownloadCard(
                        download = download,
                        onPause = viewModel::pause,
                        onResume = viewModel::resume,
                        onCancel = viewModel::cancel,
                        onRetry = viewModel::retry,
                        onDelete = viewModel::delete
                    )
                }
            }
        }
    }
}

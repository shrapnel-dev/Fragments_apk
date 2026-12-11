package com.shazaya.app.ui.screens.torrent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shazaya.app.R
import com.shazaya.app.ui.components.ShazayaTopBar

@Composable
fun TorrentScreen(
    onBack: () -> Unit,
    viewModel: TorrentViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var magnet by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        ShazayaTopBar(title = stringResource(R.string.torrent), onBack = onBack)

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = magnet,
                onValueChange = { magnet = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.torrent_hint)) },
                minLines = 2
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { viewModel.addMagnet(magnet) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.add_torrent))
                }
                OutlinedButton(
                    onClick = viewModel::pauseAll,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.pause))
                }
                OutlinedButton(
                    onClick = viewModel::resumeAll,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.resume))
                }
            }

            state?.let { torrentState ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            torrentState.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                        LinearProgressIndicator(
                            progress = { torrentState.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "${torrentState.progressPercent}% · " +
                                viewModel.formatSpeed(torrentState.downloadRateBps),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

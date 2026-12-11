package com.shazaya.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Globe
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shazaya.app.R
import com.shazaya.app.core.isValidUrl
import com.shazaya.app.ui.components.LinkInputBar
import com.shazaya.app.ui.navigation.Routes
import com.shazaya.app.ui.theme.GradientEnd
import com.shazaya.app.ui.theme.GradientStart

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    onAnalyze: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val activeDownloads by viewModel.activeDownloads.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(
                    brush = Brush.linearGradient(listOf(GradientStart, GradientEnd)),
                    shape = RoundedCornerShape(28.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (activeDownloads > 0) {
                        stringResource(R.string.active_downloads, activeDownloads)
                    } else {
                        stringResource(R.string.no_active_downloads)
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Icon(
                    Icons.Filled.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        val urlText = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }

        LinkInputBar(
            value = urlText.value,
            onValueChange = { urlText.value = it },
            onAnalyze = { url ->
                if (url.isValidUrl()) onAnalyze(url)
            }
        )

        Button(
            onClick = {
                if (urlText.value.isValidUrl()) {
                    onAnalyze(urlText.value)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Text(
                text = stringResource(R.string.analyze_button),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(Modifier.height(4.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction(
                icon = Icons.Filled.Globe,
                label = stringResource(R.string.browser),
                modifier = Modifier.weight(1f)
            ) { onNavigate(Routes.browser()) }
            QuickAction(
                icon = Icons.Filled.Shield,
                label = stringResource(R.string.torrent),
                modifier = Modifier.weight(1f)
            ) { onNavigate(Routes.TORRENT) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction(
                icon = Icons.Filled.Lock,
                label = stringResource(R.string.vault),
                modifier = Modifier.weight(1f)
            ) { onNavigate(Routes.VAULT_LOCK) }
            QuickAction(
                icon = Icons.Filled.Queue,
                label = stringResource(R.string.queue),
                modifier = Modifier.weight(1f)
            ) { onNavigate(Routes.QUEUE) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction(
                icon = Icons.Filled.History,
                label = stringResource(R.string.history),
                modifier = Modifier.weight(1f)
            ) { onNavigate(Routes.HISTORY) }
            QuickAction(
                icon = Icons.Filled.Settings,
                label = stringResource(R.string.settings),
                modifier = Modifier.weight(1f)
            ) { onNavigate(Routes.SETTINGS) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Text(label, style = MaterialTheme.typography.titleSmall)
        }
    }
}

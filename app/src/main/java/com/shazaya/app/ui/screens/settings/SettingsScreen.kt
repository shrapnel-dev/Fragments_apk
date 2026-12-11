package com.shazaya.app.ui.screens.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shazaya.app.R
import com.shazaya.app.ui.components.ShazayaTopBar
import com.shazaya.app.ui.theme.THEME_DARK
import com.shazaya.app.ui.theme.THEME_LIGHT
import com.shazaya.app.ui.theme.THEME_SYSTEM
import com.shazaya.app.util.LocaleHelper

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenCookies: () -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val defaultQuality by viewModel.defaultQuality.collectAsStateWithLifecycle()
    val downloadFolderUri by viewModel.downloadFolderUri.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            viewModel.setDownloadFolderUri(it.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ShazayaTopBar(title = stringResource(R.string.settings), onBack = onBack)

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingsSection(title = stringResource(R.string.language)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LocaleHelper.supportedLanguages.forEach { (code, label) ->
                        FilterChip(
                            selected = language == code,
                            onClick = { viewModel.setLanguage(code) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            SettingsSection(title = stringResource(R.string.theme)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = themeMode == THEME_DARK,
                        onClick = { viewModel.setThemeMode(THEME_DARK) },
                        label = { Text(stringResource(R.string.theme_dark)) }
                    )
                    FilterChip(
                        selected = themeMode == THEME_LIGHT,
                        onClick = { viewModel.setThemeMode(THEME_LIGHT) },
                        label = { Text(stringResource(R.string.theme_light)) }
                    )
                    FilterChip(
                        selected = themeMode == THEME_SYSTEM,
                        onClick = { viewModel.setThemeMode(THEME_SYSTEM) },
                        label = { Text(stringResource(R.string.theme_system)) }
                    )
                }
            }

            SettingsSection(title = stringResource(R.string.default_quality)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("best", "1080p", "720p", "480p", "360p", "audio").forEach { quality ->
                        FilterChip(
                            selected = defaultQuality == quality,
                            onClick = { viewModel.setDefaultQuality(quality) },
                            label = { Text(quality) }
                        )
                    }
                }
            }

            SettingsSection(title = stringResource(R.string.download_folder)) {
                OutlinedButton(onClick = { folderPicker.launch(null) }) {
                    Text(
                        text = downloadFolderUri.ifBlank { stringResource(R.string.grant) },
                        maxLines = 1
                    )
                }
            }

            SettingsSection(title = stringResource(R.string.cookies)) {
                OutlinedButton(onClick = onOpenCookies) {
                    Text(stringResource(R.string.import_cookies))
                }
            }

            SettingsSection(title = stringResource(R.string.clear_cache)) {
                OutlinedButton(onClick = { viewModel.clearCache {} }) {
                    Text(stringResource(R.string.clear_cache))
                }
            }

            SettingsSection(title = stringResource(R.string.about)) {
                OutlinedButton(onClick = onOpenAbout) {
                    Text(stringResource(R.string.about))
                }
            }

            Text(
                text = stringResource(R.string.privacy_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

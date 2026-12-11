package com.shazaya.app.ui.screens.cookies

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.shazaya.app.R
import androidx.hilt.navigation.compose.hiltViewModel
import com.shazaya.app.data.prefs.CookieStore
import com.shazaya.app.ui.components.ShazayaTopBar

@Composable
fun CookiesScreen(
    onBack: () -> Unit,
    viewModel: CookiesViewModel = hiltViewModel()
) {
    val cookieStore = viewModel.cookieStore
    val context = LocalContext.current
    var hasCookies by remember { mutableStateOf(cookieStore.hasCookies()) }
    var message by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            try {
                val temp = java.io.File(context.cacheDir, "imported_cookies.txt")
                context.contentResolver.openInputStream(it)?.use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
                val imported = cookieStore.importFrom(temp)
                temp.delete()
                hasCookies = cookieStore.hasCookies()
                message = if (imported) {
                    context.getString(R.string.cookies_imported)
                } else {
                    context.getString(R.string.error_generic)
                }
            } catch (_: Exception) {
                message = context.getString(R.string.error_generic)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ShazayaTopBar(title = stringResource(R.string.cookies), onBack = onBack)

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (hasCookies) {
                            stringResource(R.string.cookies_imported)
                        } else {
                            stringResource(R.string.import_cookies)
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Netscape cookies.txt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { filePicker.launch(arrayOf("*/*")) }) {
                            Text(stringResource(R.string.import_cookies))
                        }
                        OutlinedButton(onClick = {
                            cookieStore.clear()
                            hasCookies = false
                            message = context.getString(R.string.cookies_cleared)
                        }) {
                            Text(stringResource(R.string.clear_cookies))
                        }
                    }
                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

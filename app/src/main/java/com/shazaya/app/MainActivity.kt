package com.shazaya.app

import android.content.Intent
import android.os.Bundle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shazaya.app.util.LocaleHelper
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.shazaya.app.ui.navigation.ShazayaNavHost
import com.shazaya.app.ui.theme.ShazayaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    var pendingSharedUrl by mutableStateOf<String?>(null)
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val themeMode by themeViewModel.themeMode.collectAsStateWithLifecycle()
            val language by themeViewModel.language.collectAsStateWithLifecycle()
            val localizedContext = remember(language) {
                LocaleHelper.localizedContext(applicationContext, language)
            }
            CompositionLocalProvider(LocalContext provides localizedContext) {
                ShazayaTheme(themeMode = themeMode) {
                    ShazayaNavHost(sharedUrl = pendingSharedUrl)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent ?: return
        val url = when (intent.action) {
            Intent.ACTION_SEND ->
                if (intent.type == "text/plain") intent.getStringExtra(Intent.EXTRA_TEXT) else null
            Intent.ACTION_VIEW -> intent.data?.toString()
            else -> null
        }
        if (!url.isNullOrBlank()) {
            pendingSharedUrl = url
        }
    }

    fun consumeSharedUrl() {
        pendingSharedUrl = null
    }
}

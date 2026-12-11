package com.shazaya.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shazaya.app.data.repo.SettingsRepository
import com.shazaya.app.ui.theme.THEME_DARK
import com.shazaya.app.ui.theme.THEME_LIGHT
import com.shazaya.app.ui.theme.THEME_SYSTEM
import com.shazaya.app.util.LocaleHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val themeMode: StateFlow<Int> = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), THEME_SYSTEM)

    val language: StateFlow<String> = settingsRepository.language
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LocaleHelper.LANG_AR)

    val defaultQuality: StateFlow<String> = settingsRepository.defaultQuality
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "best")

    val downloadFolderUri: StateFlow<String> = settingsRepository.downloadFolderUri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setThemeMode(mode: Int) = viewModelScope.launch {
        settingsRepository.setThemeMode(mode)
    }

    fun setLanguage(lang: String) = viewModelScope.launch {
        settingsRepository.setLanguage(lang)
    }

    fun setDefaultQuality(quality: String) = viewModelScope.launch {
        settingsRepository.setDefaultQuality(quality)
    }

    fun setDownloadFolderUri(uri: String) = viewModelScope.launch {
        settingsRepository.setDownloadFolderUri(uri)
    }

    fun clearCache(onDone: () -> Unit) {
        settingsRepository.clearCache()
        onDone()
    }
}

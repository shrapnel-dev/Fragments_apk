package com.shazaya.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "shazaya_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = intPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val DOWNLOAD_FOLDER_URI = stringPreferencesKey("download_folder_uri")
        val SMART_PASTE = booleanPreferencesKey("smart_paste")
    }

    val themeMode: Flow<Int> = context.dataStore.data.map { it[Keys.THEME_MODE] ?: 0 }
    val language: Flow<String> = context.dataStore.data.map { it[Keys.LANGUAGE] ?: "ar" }
    val defaultQuality: Flow<String> = context.dataStore.data.map { it[Keys.DEFAULT_QUALITY] ?: "best" }
    val downloadFolderUri: Flow<String> = context.dataStore.data.map { it[Keys.DOWNLOAD_FOLDER_URI] ?: "" }
    val smartPaste: Flow<Boolean> = context.dataStore.data.map { it[Keys.SMART_PASTE] ?: true }

    suspend fun setThemeMode(mode: Int) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setDefaultQuality(quality: String) {
        context.dataStore.edit { it[Keys.DEFAULT_QUALITY] = quality }
    }

    suspend fun setDownloadFolderUri(uri: String) {
        context.dataStore.edit { it[Keys.DOWNLOAD_FOLDER_URI] = uri }
    }

    suspend fun setSmartPaste(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SMART_PASTE] = enabled }
    }
}

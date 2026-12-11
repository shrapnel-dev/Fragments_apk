package com.shazaya.app.data.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VaultPrefs @Inject constructor(context: Context) {

    private val prefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "vault_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            context.getSharedPreferences("vault_prefs", Context.MODE_PRIVATE)
        }
    }

    var pinHash: String
        get() = prefs.getString(KEY_PIN_HASH, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PIN_HASH, value).apply()

    var hasVault: Boolean
        get() = prefs.getBoolean(KEY_HAS_VAULT, false)
        set(value) = prefs.edit().putBoolean(KEY_HAS_VAULT, value).apply()

    var biometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC, false)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC, value).apply()

    var lastLockedAt: Long
        get() = prefs.getLong(KEY_LAST_LOCKED, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_LOCKED, value).apply()

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_HAS_VAULT = "has_vault"
        private const val KEY_BIOMETRIC = "biometric_enabled"
        private const val KEY_LAST_LOCKED = "last_locked_at"
    }
}

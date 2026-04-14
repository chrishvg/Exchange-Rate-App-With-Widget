package com.example.exchangerate.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object Secrets {
    private const val PREFS_NAME = "secure_prefs"
    private const val PREF_KEY_STORED_API_KEY = "stored_api_key"
    private const val KEY_API_KEY = "API_KEY"

    fun saveApiKey(context: Context, apiKey: String) {
        try {
            val sharedPrefs = getEncryptedPrefs(context)
            sharedPrefs.edit().putString(PREF_KEY_STORED_API_KEY, apiKey).apply()
        } catch (e: Exception) {
            // Log error or handle gracefully if encryption fails
        }
    }

    fun getApiKey(context: Context): String {
        return try {
            getEncryptedPrefs(context).getString(PREF_KEY_STORED_API_KEY, KEY_API_KEY) ?: KEY_API_KEY
        } catch (e: Exception) {
            // Fallback to the hardcoded KEY_API_KEY if EncryptedSharedPreferences fails
            // This is common on HyperOS/Android 15+ devices where Keystore might be corrupted
            KEY_API_KEY
        }
    }

    private fun getEncryptedPrefs(context: Context) = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
}

package com.example.exchangerate.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object Secrets {
    private const val PREFS_NAME = "secure_prefs"
    private const val KEY_API_KEY = "API_KEY"

    fun saveApiKey(context: Context, apiKey: String) {
        val sharedPrefs = getEncryptedPrefs(context)
        sharedPrefs.edit().putString(KEY_API_KEY, apiKey).apply()
    }

    fun getApiKey(context: Context): String? {
        // Retrieve the API key or fallback to a placeholder if none is set
        return getEncryptedPrefs(context).getString(KEY_API_KEY, null)
    }

    private fun getEncryptedPrefs(context: Context) = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
}

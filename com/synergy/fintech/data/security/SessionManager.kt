package com.synergy.fintech.data.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(@ApplicationContext private val context: Context) {
    private val prefs by lazy {
        EncryptedSharedPreferences.create(
            context,
            "secure_fintech_session",
            MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveSession(token: String, expiresAt: Long, userId: String) {
        prefs.edit().apply {
            putString("access_token", token)
            putLong("expires_at", expiresAt)
            putString("user_id", userId)
        }.apply()
    }

    fun getAccessToken(): String? = prefs.getString("access_token", null)
    fun getUserId(): String = prefs.getString("user_id", "").orEmpty()
    fun isSessionValid(): Boolean = prefs.getLong("expires_at", 0) > System.currentTimeMillis()
    fun clearSession() = prefs.edit().clear().apply()
}
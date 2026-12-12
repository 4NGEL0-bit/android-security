package com.student.securemessenger.data.local

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.student.securemessenger.core.utils.Constants

/**
 * 🔐 SecureStorage - EncryptedSharedPreferences Wrapper
 */
object SecureStorage {

    private const val TAG = "SecureStorage"
    private var sharedPreferences: SharedPreferences? = null

    /**
     * Initialize encrypted SharedPreferences
     */
    fun init(context: Context) {
        if (sharedPreferences != null) {
            Log.d(TAG, "Already initialized")
            return
        }

        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            sharedPreferences = EncryptedSharedPreferences.create(
                context,
                Constants.PREF_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            Log.d(TAG, "✅ SecureStorage initialized")

        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to initialize: ${e.message}")
            sharedPreferences = context.getSharedPreferences(
                Constants.PREF_FILE_NAME,
                Context.MODE_PRIVATE
            )
        }
    }

    private fun getPrefs(): SharedPreferences {
        return sharedPreferences
            ?: throw IllegalStateException("SecureStorage not initialized!")
    }

    // ==================== USER DATA ====================

    fun saveUserName(name: String) {
        getPrefs().edit().putString(Constants.PREF_USER_NAME, name).apply()
        Log.d(TAG, "✅ User name saved")
    }

    fun getUserName(): String {
        return getPrefs().getString(Constants.PREF_USER_NAME, "") ?: ""
    }

    fun saveUserEmail(email: String) {
        getPrefs().edit().putString(Constants.PREF_USER_EMAIL, email).apply()
        Log.d(TAG, "✅ User email saved")
    }

    fun getUserEmail(): String {
        return getPrefs().getString(Constants.PREF_USER_EMAIL, "") ?: ""
    }

    fun saveUserAvatar(avatarUrl: String) {
        getPrefs().edit().putString(Constants.PREF_USER_AVATAR, avatarUrl).apply()
        Log.d(TAG, "✅ User avatar saved")
    }

    fun getUserAvatar(): String {
        return getPrefs().getString(Constants.PREF_USER_AVATAR, "") ?: ""
    }

    // ==================== LOGIN STATE ====================

    fun setLoggedIn(isLoggedIn: Boolean) {
        getPrefs().edit().putBoolean(Constants.PREF_IS_LOGGED_IN, isLoggedIn).apply()
        Log.d(TAG, "✅ Login state saved: $isLoggedIn")
    }

    fun isLoggedIn(): Boolean {
        return getPrefs().getBoolean(Constants.PREF_IS_LOGGED_IN, false)
    }

    // ==================== UTILITY ====================

    fun clearAll() {
        getPrefs().edit().clear().apply()
        Log.d(TAG, "🗑️ All secure storage cleared")
    }

    fun saveString(key: String, value: String) {
        getPrefs().edit().putString(key, value).apply()
    }

    fun getString(key: String, defaultValue: String = ""): String {
        return getPrefs().getString(key, defaultValue) ?: defaultValue
    }
}
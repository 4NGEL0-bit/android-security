package com.student.securemessenger.core.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Log
import com.student.securemessenger.core.utils.Constants
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * 🔐 KeyStoreHelper - Hardware-Backed Key Management
 *
 * This class manages AES encryption keys using Android Keystore.
 * Keys are stored in hardware (TEE) and NEVER leave the device.
 *
 * Security Requirement B: Hardware-Backed Keys
 */
object KeyStoreHelper {

    private const val TAG = "KeyStoreHelper"

    // Lazy initialization of KeyStore
    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(Constants.ANDROID_KEYSTORE).apply {
            load(null)
        }
    }

    /**
     * Get or create the AES encryption key
     *
     * If key exists → return it
     * If key doesn't exist → generate new one
     */
    fun getOrCreateKey(): SecretKey {
        return try {
            // Try to get existing key
            val existingKey = keyStore.getKey(Constants.KEYSTORE_ALIAS, null) as? SecretKey

            if (existingKey != null) {
                Log.d(TAG, "✅ Using existing key from Keystore")
                existingKey
            } else {
                Log.d(TAG, "🔑 Generating new key in Keystore")
                generateNewKey()
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error getting key: ${e.message}")
            // If any error, generate new key
            generateNewKey()
        }
    }

    /**
     * Generate a new AES-256 key in hardware
     */
    private fun generateNewKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            Constants.ANDROID_KEYSTORE
        )

        val keySpec = KeyGenParameterSpec.Builder(
            Constants.KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(Constants.AES_KEY_SIZE)
            // Key can only be used if user has authenticated (optional extra security)
            // .setUserAuthenticationRequired(true)
            // .setUserAuthenticationValidityDurationSeconds(300)
            .setRandomizedEncryptionRequired(true)
            .build()

        keyGenerator.init(keySpec)
        val key = keyGenerator.generateKey()

        Log.d(TAG, "✅ New AES-256 key generated in hardware")
        return key
    }

    /**
     * Check if key exists in Keystore
     */
    fun keyExists(): Boolean {
        return try {
            keyStore.containsAlias(Constants.KEYSTORE_ALIAS)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error checking key: ${e.message}")
            false
        }
    }

    /**
     * Delete the key (for logout/reset)
     */
    fun deleteKey() {
        try {
            if (keyExists()) {
                keyStore.deleteEntry(Constants.KEYSTORE_ALIAS)
                Log.d(TAG, "🗑️ Key deleted from Keystore")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error deleting key: ${e.message}")
        }
    }
}
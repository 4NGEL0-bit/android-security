package com.student.securemessenger.core.security

import android.util.Base64
import android.util.Log
import com.student.securemessenger.core.utils.Constants
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

/**
 * 🔐 CryptoManager - AES Encryption Engine
 *
 * This class handles all encryption/decryption operations.
 * Uses AES-256-GCM for authenticated encryption.
 *
 * Security Requirement A: Client-Side Encryption
 *
 * IMPORTANT: Plain text NEVER leaves the device!
 */
object CryptoManager {

    private const val TAG = "CryptoManager"

    /**
     * Encrypt a plain text message
     *
     * @param plainText The readable message
     * @return Base64 encoded string (IV + CipherText) or null if error
     */
    fun encrypt(plainText: String): String? {
        return try {
            // Get key from hardware
            val secretKey = KeyStoreHelper.getOrCreateKey()

            // Initialize cipher for encryption
            val cipher = Cipher.getInstance(Constants.AES_MODE)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)

            // Get the IV (Initialization Vector) - randomly generated
            val iv = cipher.iv

            // Encrypt the message
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

            // Combine IV + encrypted data
            val combined = ByteArray(iv.size + encryptedBytes.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encryptedBytes, 0, combined, iv.size, encryptedBytes.size)

            // Encode to Base64 for safe storage/transmission
            val result = Base64.encodeToString(combined, Base64.NO_WRAP)

            Log.d(TAG, "✅ Message encrypted successfully")
            result

        } catch (e: Exception) {
            Log.e(TAG, "❌ Encryption failed: ${e.message}")
            null
        }
    }

    /**
     * Decrypt an encrypted message
     *
     * @param encryptedText Base64 encoded string (IV + CipherText)
     * @return The original plain text or null if error
     */
    fun decrypt(encryptedText: String): String? {
        return try {
            // Get key from hardware
            val secretKey = KeyStoreHelper.getOrCreateKey()

            // Decode from Base64
            val combined = Base64.decode(encryptedText, Base64.NO_WRAP)

            // Extract IV (first 12 bytes for GCM)
            val iv = combined.copyOfRange(0, Constants.GCM_IV_LENGTH)

            // Extract encrypted data (rest of the bytes)
            val encryptedBytes = combined.copyOfRange(Constants.GCM_IV_LENGTH, combined.size)

            // Initialize cipher for decryption
            val cipher = Cipher.getInstance(Constants.AES_MODE)
            val spec = GCMParameterSpec(Constants.GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)

            // Decrypt
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            val result = String(decryptedBytes, Charsets.UTF_8)

            Log.d(TAG, "✅ Message decrypted successfully")
            result

        } catch (e: Exception) {
            Log.e(TAG, "❌ Decryption failed: ${e.message}")
            null
        }
    }

    /**
     * Test encryption/decryption
     * Call this to verify everything works
     */
    fun testEncryption(): Boolean {
        val testMessage = "Hello, SecureMessenger!"

        Log.d(TAG, "🧪 Testing encryption...")
        Log.d(TAG, "📝 Original: $testMessage")

        val encrypted = encrypt(testMessage)
        if (encrypted == null) {
            Log.e(TAG, "❌ Test failed: Encryption returned null")
            return false
        }
        Log.d(TAG, "🔒 Encrypted: $encrypted")

        val decrypted = decrypt(encrypted)
        if (decrypted == null) {
            Log.e(TAG, "❌ Test failed: Decryption returned null")
            return false
        }
        Log.d(TAG, "🔓 Decrypted: $decrypted")

        val success = testMessage == decrypted
        if (success) {
            Log.d(TAG, "✅ Test PASSED!")
        } else {
            Log.e(TAG, "❌ Test FAILED: Messages don't match")
        }

        return success
    }
}